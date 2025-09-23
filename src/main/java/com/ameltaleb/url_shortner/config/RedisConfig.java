package com.ameltaleb.url_shortner.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * REPOSIBILITY: Configure how Spring connects to and communicates with Redis
 * ROLE: Set up connection pooling, serialization, and Redis template
 * 
 * This is infrastructure configuration that Spring Boot doesn't auto-configure perfectly
 */
@Configuration 
public class RedisConfig {
    
    /**
     * Creates a RedisTemplate bean that we can inject anywhere
     * RedisTemplate is like a JDBC connection for Redis - it handles all operations
     */
    @Bean
    public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        
        // Tell the template which Redis server to connect to
        template.setConnectionFactory(connectionFactory);
        
        // Configure serialization (how Java objects are stored in Redis)
        
        // Keys are strings (short codes)
        template.setKeySerializer(new StringRedisSerializer());
        
        // Values are strings (original URLs)
        template.setValueSerializer(new StringRedisSerializer());
        
        // Hash keys and values (if we use Redis hashes later)
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new StringRedisSerializer());
        
        // Finalize setup
        template.afterPropertiesSet();
        return template;
    }
}
