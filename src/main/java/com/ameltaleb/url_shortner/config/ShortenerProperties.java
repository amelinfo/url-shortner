package com.ameltaleb.url_shortner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for URL shortener customization
 * Loads values from application.properties with validation
 */
@Validated
@ConfigurationProperties(prefix = "shortener")
public record ShortenerProperties(
    String baseUrl,
    int codeLength,
    int maxAttempts
) {
    public ShortenerProperties {
        // Validation logic
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "http://localhost:8080"; // Sensible default
        }
        if (codeLength < 4 || codeLength > 12) {
            // Default to 8 if invalid, don't throw exception at startup
            codeLength = 8;
        }
        if (maxAttempts < 1 || maxAttempts > 10) {
            // Default to 3 if invalid
            maxAttempts = 3;
        }
    }

        /**
     * Alternative constructor for when properties are missing entirely
     */
    public ShortenerProperties() {
        this("http://localhost:8080", 8, 3);
    }
    
}