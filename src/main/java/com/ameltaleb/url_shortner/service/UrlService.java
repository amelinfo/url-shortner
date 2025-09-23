package com.ameltaleb.url_shortner.service;

import com.ameltaleb.url_shortner.config.ShortenerProperties;
import com.ameltaleb.url_shortner.repository.UrlRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Core business logic for URL shortening operations
 * Handles URL validation, short code generation, and collision detection
 */
@Service
public class UrlService {
    
    private final UrlRepository urlRepository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final ShortenerProperties properties;
    
    public UrlService(UrlRepository urlRepository, 
                     ShortCodeGenerator shortCodeGenerator,
                     ShortenerProperties properties) {
        this.urlRepository = urlRepository;
        this.shortCodeGenerator = shortCodeGenerator;
        this.properties = properties;
    }
    
    /**
     * Shorten a long URL by generating a unique short code
     * Implements retry logic for handling rare code collisions
     */
    public String shortenUrl(String originalUrl) {
        // Validate URL format
        validateUrl(originalUrl);
        
        // Generate unique short code with collision detection
        String shortCode = generateUniqueShortCode();
        
        // Store mapping in Redis
        urlRepository.save(shortCode, originalUrl);
        
        // Build full short URL
        return buildShortUrl(shortCode);
    }
    
    /**
     * Retrieve original URL for redirection
     */
    public String getOriginalUrl(String shortCode) {
        if (shortCode == null || shortCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Short code cannot be empty");
        }
        
        if (shortCode.length() > properties.codeLength()) {
            throw new IllegalArgumentException("Invalid short code format");
        }
        
        String originalUrl = urlRepository.findOriginalUrl(shortCode);
        
        if (originalUrl == null) {
            throw new ShortUrlNotFoundException("Short URL not found: " + shortCode);
        }
        
        return originalUrl;
    }
    
    /**
     * Generate a unique short code with collision detection
     */
    private String generateUniqueShortCode() {
        for (int attempt = 0; attempt < properties.maxAttempts(); attempt++) {
            String shortCode = shortCodeGenerator.generate(properties.codeLength());
            
            if (!urlRepository.exists(shortCode)) {
                return shortCode;
            }
            
            // Log collision for monitoring (rare but possible)
            System.out.println("Short code collision detected: " + shortCode);
        }
        
        throw new IllegalStateException(
            "Failed to generate unique short code after " + properties.maxAttempts() + " attempts");
    }
    
    /**
     * Validate URL format and accessibility
     */
    private void validateUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL cannot be empty");
        }
        
        try {
            URI uri = new URI(url);
            
            // Require http/https protocols
            if (!"http".equals(uri.getScheme()) && !"https".equals(uri.getScheme())) {
                throw new IllegalArgumentException("URL must use HTTP or HTTPS protocol");
            }
            
            // Basic length validation
            if (url.length() > 2048) {
                throw new IllegalArgumentException("URL must be less than 2048 characters");
            }
            
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid URL format: " + e.getMessage());
        }
    }
    
    /**
     * Build complete short URL from base URL and short code
     */
    private String buildShortUrl(String shortCode) {
        return UriComponentsBuilder.fromHttpUrl(properties.baseUrl())
                .path("/{shortCode}")
                .buildAndExpand(shortCode)
                .toUriString();
    }
    
    /**
     * Custom exception for short URL not found
     */
    public static class ShortUrlNotFoundException extends RuntimeException {
        public ShortUrlNotFoundException(String message) {
            super(message);
        }
    }
}