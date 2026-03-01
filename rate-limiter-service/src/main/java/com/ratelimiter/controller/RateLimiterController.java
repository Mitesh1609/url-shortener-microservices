package com.ratelimiter.controller;

import com.ratelimiter.dto.RateLimitRequest;
import com.ratelimiter.dto.RateLimitResponse;
import com.ratelimiter.service.RateLimiterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rate-limit")
public class RateLimiterController {

    @Autowired
    private RateLimiterService rateLimiterService;

    @PostMapping("/check")
    public ResponseEntity<RateLimitResponse> checkRateLimit(@RequestBody RateLimitRequest request) {
        RateLimitResponse response = rateLimiterService.checkRateLimit(
                request.getIdentifier(),
                request.getResource()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/reset/{identifier}/{resource}")
    public ResponseEntity<String> resetRateLimit(
            @PathVariable String identifier,
            @PathVariable String resource
    ) {
        rateLimiterService.resetRateLimit(identifier, resource);
        return ResponseEntity.ok("Rate limit reset");
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Rate Limiter Service is running");
    }
}
