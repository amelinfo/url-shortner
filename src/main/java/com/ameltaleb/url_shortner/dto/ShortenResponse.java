package com.ameltaleb.url_shortner.dto;


/**
 * DTO for URL shortening responses
 * Provides clear JSON property names for API consumers
 */
public record ShortenResponse(
    String shortUrl,
    String originalUrl,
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