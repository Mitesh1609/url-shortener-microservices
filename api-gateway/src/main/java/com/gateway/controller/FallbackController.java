package com.gateway.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    private static final Logger logger = LoggerFactory.getLogger(FallbackController.class);

    @PostMapping("/shorten")
    public ResponseEntity<Map<String, String>> shortenFallback() {
        logger.warn("Fallback triggered for shorten-url endpoint");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "error", "URL Shortener service is temporarily unavailable",
                        "message", "Please try again later",
                        "fallback_triggered", "true"
                ));
    }
}
