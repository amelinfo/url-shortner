package com.ameltaleb.url_shortner.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for URL shortening responses
 * Provides clear JSON property names for API consumers
 */
public record ShortenResponse(
    @JsonProperty("shortUrl")
    String shortUrl,
    
    @JsonProperty("originalUrl") 
    String originalUrl,
    
    @JsonProperty("shortCode")
    String shortCode
) {
    /**
     * Factory method for creating responses
     */
    public static ShortenResponse of(String baseUrl, String shortCode, String originalUrl) {
        String shortUrl = baseUrl + "/" + shortCode;
        return new ShortenResponse(shortUrl, originalUrl, shortCode);
    }
}