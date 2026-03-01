package com.ratelimiter.dto;

import lombok.Data;

@Data
public class RateLimitRequest {
    private String identifier; // IP address or API key
    private String resource;   // e.g., "shorten-url"
}
