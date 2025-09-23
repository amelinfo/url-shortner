package com.ameltaleb.url_shortner.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * REPOSIBILITY: Generate unique, URL-friendly short codes
 * Choose the best encoding strategy for compactness and safety -->
 * 
 * Base62 vs Base64 for URLs:
 *   Base62 (A-Z, a-z, 0-9): URL-safe by default - no special characters
 *   Base64 (A-Z, a-z, 0-9, +, /, =): Not URL-safe - requires encoding
 * Base62 vs Base64 for Output Lengths:
 *   Base62: Fixed length (exactly 8 characters)
 *   Base64: Variable length (depends on byte encoding)
 * Base62 vs Base64 for Collision Probability:
 *   Base62: 62^length combinations (e.g., 62^8 = 218 trillion)
 *   Base64: 64^length combinations (e.g., 64^6 = 68.7 billion)
 * 
 * Conclusion: Base62 is preferred for URL shorteners due to its URL safety and large combination space.
 */
@Component
public class ShortCodeGenerator {
    
    // Base62 characters: A-Z, a-z, 0-9 (URL-safe, no special characters)
    private static final String BASE62_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int BASE62_BASE = BASE62_CHARS.length();
    
    // Cryptographically secure random number generator

    private final SecureRandom secureRandom;
    
    public ShortCodeGenerator() {
        this.secureRandom = new SecureRandom();
    }
    
    /**
     * Generates a random short code of specified length
     * Example: generate(6) might return "aBc123"
     */
    public String generate(int length) {
        if (length < 4) {
            throw new IllegalArgumentException("Code length must be at least 4 characters");
        }
        if (length > 12) {
            throw new IllegalArgumentException("Code length must be at most 12 characters");
        }
        StringBuilder code = new StringBuilder(length);
        
        for (int i = 0; i < length; i++) {
            int randomIndex = secureRandom.nextInt(BASE62_BASE);
            code.append(BASE62_CHARS.charAt(randomIndex));
        }
        
        return code.toString();
    }
}

