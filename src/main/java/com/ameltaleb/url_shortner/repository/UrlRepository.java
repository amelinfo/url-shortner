package com.ameltaleb.url_shortner.repository;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

/**
 * REPOSIBILITY: Bridge between our application and Redis database
 * ROLE: Handles all data storage and retrieval operations
 * 
 * This is where we translate business operations into Redis commands
 */
@Repository  // Spring annotation marking this as a data access component
public class UrlRepository {
    
    private final RedisTemplate<String, String> redisTemplate;
    
    // Prefix for all Redis keys to avoid conflicts with other data
    private static final String KEY_PREFIX = "url:";
    
    // URLs expire after 30 days to prevent database bloat
    private static final long DEFAULT_TTL = 30L; // 30 days TTL
    
    public UrlRepository(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    
    /**
     * Saves a short code to URL mapping in Redis with expiration
     * KEY: "url:abc123", VALUE: "https://example.com", TTL: 30 days
     */
    public void save(String shortCode, String originalUrl) {
        String key = KEY_PREFIX + shortCode;
        // Redis command: SET url:abc123 "https://example.com" EX 2592000
        redisTemplate.opsForValue().set(key, originalUrl, DEFAULT_TTL, TimeUnit.DAYS);
    }
    
    /**
     * Finds the original URL for a given short code
     */
    public String findOriginalUrl(String shortCode) {
        String key = KEY_PREFIX + shortCode;
        // Redis command: GET url:abc123
        return redisTemplate.opsForValue().get(key);
    }
    
    /**
     * Checks if a short code already exists (for collision detection)
     * Prevents two different URLs from getting the same short code
     */
    public boolean exists(String shortCode) {
        String key = KEY_PREFIX + shortCode;
        // Redis command: EXISTS url:abc123
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    /**
     * Deletes a short code mapping (for future admin features)
     */
    public boolean delete(String shortCode) {
        String key = KEY_PREFIX + shortCode;
        // Redis command: DEL url:abc123
        return Boolean.TRUE.equals(redisTemplate.delete(key));
    }
}