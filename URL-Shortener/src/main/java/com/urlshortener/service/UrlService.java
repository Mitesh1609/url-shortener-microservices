package com.urlshortener.service;

import com.urlshortener.dto.ShortenRequest;
import com.urlshortener.dto.ShortenResponse;
import com.urlshortener.model.Url;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.util.Base64Encoder;
import com.urlshortener.util.SnowflakeIdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;


@Service
@Slf4j
public class UrlService {

    private UrlRepository urlRepository;
    private static final int MAX_RETRIES = 5;
    private final String baseUrl = "shortUrl:";

    private static final Logger logger = LoggerFactory.getLogger(UrlService.class);

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;

    @Autowired
    private ShardRouter shardRouter;

    private static final String REDIS_KEY_PREFIX = "url:";

    public UrlService(UrlRepository urlRepository){
        this.urlRepository = urlRepository;
    }

    @Transactional
    //@CachePut(value = "urls", key = "#result.shortCode") takes key as return object.shortCode and value as return object.
    public ShortenResponse shortenUrl(ShortenRequest request) {
        try{
            if(urlRepository.existsByLongUrl(request.getLongUrl())){
                Optional<Url> savedUrl = urlRepository.findByLongUrl(request.getLongUrl());
                if(savedUrl.isPresent() && (savedUrl.get().getExpiresAt() == null || LocalDateTime.now().isBefore(savedUrl.get().getExpiresAt()))) {
                    String shortUrl = baseUrl + "/" + savedUrl.get().getShortCode();
                    return new ShortenResponse(shortUrl, request.getLongUrl(), savedUrl.get().getShortCode());
                }
            }

            // 1. Generate unique Snowflake ID
            long id = snowflakeIdGenerator.nextId();
            logger.debug("Generated Snowflake ID: {}", id);

            // 2. Convert to Base64 short code
            String shortCode = Base64Encoder.encode(id);
            logger.debug("Short code: {}", shortCode);

            // 3. Determine shard
            shardRouter.routeToShard(id);
            int shardId = shardRouter.getShardId(id);
            logger.info("Routing to shard: {}", shardId);

            Url url = new Url();
            url.setId(id);  // Set the Snowflake ID
            url.setShortCode(shortCode);
            url.setLongUrl(request.getLongUrl());

            if (request.getExpiryDays() != null) {
                url.setExpiresAt(LocalDateTime.now().plusDays(request.getExpiryDays()));
            }

            urlRepository.save(url);

            String shortUrl = baseUrl + "/" + shortCode;
            return new ShortenResponse(shortUrl, request.getLongUrl(), shortCode);
        }
        finally {
            // Always clear shard context
            shardRouter.clearRouting();
        }
    }

    @Cacheable(value = "urls", key = "#shortCode")
    public String getLongUrl(String shortCode) {
        log.info("Cache MISS - Fetching from DB: {}", shortCode);
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new RuntimeException("URL not found"));

        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("URL has expired");
        }

        return url.getLongUrl();
    }

    private String generateUniqueShortCode() {
        int attempts = 0;
        while (attempts < MAX_RETRIES) {
            String shortCode = Base64Encoder.generateShortCode();
            if (!urlRepository.existsByShortCode(shortCode)) {
                return shortCode;
            }
            attempts++;
        }
        throw new RuntimeException("Unable to generate unique short code");
    }
}
