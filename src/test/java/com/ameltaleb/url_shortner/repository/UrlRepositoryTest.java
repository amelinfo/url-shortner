package com.ameltaleb.url_shortner.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;



class UrlRepositoryTest {

    private RedisTemplate<String, String> redisTemplate;
    private ValueOperations<String, String> valueOperations;
    private UrlRepository urlRepository;

    @BeforeEach
    void setUp() {
        redisTemplate = mock(RedisTemplate.class);
        valueOperations = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        urlRepository = new UrlRepository(redisTemplate);
    }

    @Test
    void testSaveStoresValueWithTTL() {
        String shortCode = "abc123";
        String originalUrl = "https://example.com";
        urlRepository.save(shortCode, originalUrl);

        verify(valueOperations).set(
                eq("url:" + shortCode),
                eq(originalUrl),
                eq(30L),
                eq(TimeUnit.DAYS)
        );
    }

    @Test
    void testFindOriginalUrlReturnsValue() {
        String shortCode = "abc123";
        String expectedUrl = "https://example.com";
        when(valueOperations.get("url:" + shortCode)).thenReturn(expectedUrl);

        String result = urlRepository.findOriginalUrl(shortCode);

        assertEquals(expectedUrl, result);
        verify(valueOperations).get("url:" + shortCode);
    }

    @Test
    void testExistsReturnsTrueIfKeyExists() {
        String shortCode = "abc123";
        when(redisTemplate.hasKey("url:" + shortCode)).thenReturn(true);

        assertTrue(urlRepository.exists(shortCode));
        verify(redisTemplate).hasKey("url:" + shortCode);
    }

    @Test
    void testExistsReturnsFalseIfKeyDoesNotExist() {
        String shortCode = "abc123";
        when(redisTemplate.hasKey("url:" + shortCode)).thenReturn(false);

        assertFalse(urlRepository.exists(shortCode));
        verify(redisTemplate).hasKey("url:" + shortCode);
    }

    @Test
    void testDeleteReturnsTrueIfDeleted() {
        String shortCode = "abc123";
        when(redisTemplate.delete("url:" + shortCode)).thenReturn(true);

        assertTrue(urlRepository.delete(shortCode));
        verify(redisTemplate).delete("url:" + shortCode);
    }

    @Test
    void testDeleteReturnsFalseIfNotDeleted() {
        String shortCode = "abc123";
        when(redisTemplate.delete("url:" + shortCode)).thenReturn(false);

        assertFalse(urlRepository.delete(shortCode));
        verify(redisTemplate).delete("url:" + shortCode);
    }
}