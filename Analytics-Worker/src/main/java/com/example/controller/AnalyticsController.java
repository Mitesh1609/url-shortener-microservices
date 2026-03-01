package com.example.controller;

import com.example.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/{shortCode}")
    public ResponseEntity<Map<String, Object>> getAnalytics(@PathVariable String shortCode) {
        Long clickCount = analyticsService.getClickCount(shortCode);
        return ResponseEntity.ok(Map.of(
                "shortCode", shortCode,
                "clickCount", clickCount
        ));
    }
}