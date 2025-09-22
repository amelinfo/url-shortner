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
            throw new IllegalArgumentException("shortener.base-url must be configured");
        }
        if (codeLength < 4 || codeLength > 12) {
            throw new IllegalArgumentException("shortener.code-length must be between 4 and 12");
        }
        if (maxAttempts < 1 || maxAttempts > 10) {
            throw new IllegalArgumentException("shortener.max-attempts must be between 1 and 10");
        }
    }
}