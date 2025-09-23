package com.ameltaleb.url_shortner.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;

/**
 * Main application configuration class
 * Enables configuration properties and validation
 */
@Configuration
@EnableConfigurationProperties(ShortenerProperties.class)
public class AppConfig {
    
    /**
     * Enables method-level validation in controllers
     */
    @Bean
    public MethodValidationPostProcessor methodValidationPostProcessor() {
        return new MethodValidationPostProcessor();
    }

    /**
     * Provide a default ShortenerProperties bean if configuration fails
     */
    @Bean
    public ShortenerProperties shortenerProperties() {
        try {
            return new ShortenerProperties();
        } catch (Exception e) {
            // Fallback to safe defaults if configuration is invalid
            System.err.println("Configuration error, using defaults: " + e.getMessage());
            return new ShortenerProperties("http://localhost:8080", 8, 3);
        }
    }
}