package com.ameltaleb.url_shortner.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

/**
 * Standardized error response for API exceptions
 * Includes timestamp, error message, and optional details
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
    LocalDateTime timestamp,
    int status,
    String error,
    String message,
    String path,
    String detail
) {
    public ErrorResponse {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
    
    /**
     * Creates an error response without detail
     */
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(LocalDateTime.now(), status, error, message, path, null);
    }
    
    /**
     * Creates an error response with additional detail
     */
    public static ErrorResponse of(int status, String error, String message, String path, String detail) {
        return new ErrorResponse(LocalDateTime.now(), status, error, message, path, detail);
    }
}