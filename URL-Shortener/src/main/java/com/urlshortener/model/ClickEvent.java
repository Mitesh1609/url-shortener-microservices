package com.urlshortener.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClickEvent {
    private String shortCode;
    private String longUrl;
    private LocalDateTime clickedAt;
    private String ipAddress;
    private String userAgent;
    private String referrer;
}