package com.ratelimiter.service;

import com.ratelimiter.dto.RateLimitResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class RateLimiterService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Value("${rate-limit.requests-per-minute}")
    private int requestsPerMinute;

    @Value("${rate-limit.burst-size}")
    private int burstSize;

    public RateLimitResponse checkRateLimit(String identifier, String resource) {
        String key = "rate_limit:" + resource + ":" + identifier;
        long tokens;

        log.info("rate limiter key - {}", key);
        // Get current token count
        String tokensStr = redisTemplate.opsForValue().get(key);
        log.info("rate limiter token - {}", tokensStr);

        if(tokensStr == null){
            tokens = burstSize;
            redisTemplate.opsForValue().set(key, String.valueOf(burstSize));
        }
        else {
            tokens = Long.parseLong(tokensStr);
        }

        if (tokens > 0) {
            // Allow request and decrement token
            long remaining = redisTemplate.opsForValue().decrement(key);

            log.info("rate limiter tokens remaining - {}", remaining);
            // Set expiry if this is the first request
            if (tokensStr == null) {
                redisTemplate.expire(key, 60, TimeUnit.SECONDS);
            }

            return new RateLimitResponse(true, remaining, 0);
        } else {
            // Rate limit exceeded
            Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            return new RateLimitResponse(false, 0, ttl != null ? ttl : 60);
        }
    }

    public void resetRateLimit(String identifier, String resource) {
        String key = "rate_limit:" + resource + ":" + identifier;
        redisTemplate.delete(key);
    }
}
