package com.urlshortener.contoller;

import com.urlshortener.dto.ShortenRequest;
import com.urlshortener.dto.ShortenResponse;
import com.urlshortener.model.ClickEvent;
import com.urlshortener.service.KafkaProducerService;
import com.urlshortener.service.UrlService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("web/v1/")
public class UrlController {

    private final UrlService urlService;
    private final KafkaProducerService kafkaProducerService;

    public UrlController(UrlService urlService, KafkaProducerService kafkaProducerService){
        this.urlService = urlService;
        this.kafkaProducerService = kafkaProducerService;
    }

    @PostMapping("/shorten")
    public ResponseEntity<ShortenResponse> createShortUrl( @RequestBody ShortenRequest request){
        try {
            ShortenResponse response = urlService.shortenUrl(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{shortCode}")
    public String redirect(@PathVariable String shortCode, HttpServletRequest request){
        try {
            String longUrl = urlService.getLongUrl(shortCode);

            // Publish click event asynchronously (non-blocking!)
            ClickEvent event = new ClickEvent(
                    shortCode,
                    longUrl,
                    LocalDateTime.now(),
                    getClientIp(request),
                    request.getHeader("User-Agent"),
                    request.getHeader("Referer")
            );
            kafkaProducerService.publishClickEvent(event);

            // Redirect immediately - don't wait for Kafka
            return "redirect:" + longUrl;
        } catch (Exception e) {
            throw new RuntimeException("URL not found or expired");
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Service is running");
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

}
