package com.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ShortenRequest {

    @NotBlank(message = "URL cannot be empty")
    @Pattern(regexp = "^https?://.*", message = "Invalid URL format")
    private String longUrl;

    private Long expiryDays;
}