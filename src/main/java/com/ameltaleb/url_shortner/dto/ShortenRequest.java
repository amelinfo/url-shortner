package com.ameltaleb.url_shortner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO for URL shortening requests
 * Uses validation annotations to ensure input data integrity
 */
public record ShortenRequest(
    @NotBlank(message = "URL is required")
    @Pattern(regexp = "^(https?://).+", message = "Invalid URL format")
    String url
) {
    // Compact constructor for additional validation
    public ShortenRequest {
        if (url != null && url.length() > 2048) {
            throw new IllegalArgumentException("URL must be less than 2048 characters");
        }
    }
}