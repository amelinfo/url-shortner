package com.ameltaleb.url_shortner.controller;

import com.ameltaleb.url_shortner.service.UrlService;
import com.ameltaleb.url_shortner.dto.ShortenRequest;
import com.ameltaleb.url_shortner.dto.ShortenResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/**
 * REST API endpoints for URL shortening operations
 * Follows REST conventions with proper HTTP status codes
 */
@RestController
@RequestMapping("/api")
public class UrlController {
    
    private final UrlService urlService;
    
    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }
    
    /**
     * Shorten a URL - POST /api/shorten
     * Returns 201 Created with the short URL
     */
    @PostMapping("/shorten")
    public ResponseEntity<ShortenResponse> shortenUrl(@Valid @RequestBody ShortenRequest request) {
        String shortUrl = urlService.shortenUrl(request.url());
        String shortCode = extractShortCode(shortUrl);
        
        ShortenResponse response = new ShortenResponse(shortUrl, request.url(), shortCode);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Redirect to original URL - GET /{shortCode}
     * Returns 302 Found with Location header for redirection
     */
    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirectToOriginalUrl(@PathVariable String shortCode) {
        String originalUrl = urlService.getOriginalUrl(shortCode);
        
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }
    
    /**
     * Health check endpoint - GET /api/health
     * Simple endpoint to verify API is working
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("URL Shortener API is healthy");
    }
    
    /**
     * Extract short code from full short URL
     */
    private String extractShortCode(String shortUrl) {
        // Extract the last path segment as short code
        int lastSlashIndex = shortUrl.lastIndexOf('/');
        return shortUrl.substring(lastSlashIndex + 1);
    }
}