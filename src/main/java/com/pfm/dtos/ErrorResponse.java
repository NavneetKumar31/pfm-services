package com.pfm.dtos;

import com.pfm.exceptions.ValidationError;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(
        String statusCode,
        String statusText,
        String message,
        String details,
        LocalDateTime timeStamp,
        String path,
        List<ValidationError> validationErrors
) {
    // Factory methods for different error types

    /**
     * Single error (most common case)
     */
    public static ErrorResponse of(String statusCode, String statusText, String message,  String path) {
        return new ErrorResponse(
                statusCode,
                statusText,
                message,
                null,
                LocalDateTime.now(),
                path,
                null
        );
    }

    /**
     * Error with technical details
     */
    public static ErrorResponse withDetails(String statusCode, String statusText, String message, String details, String path) {
        return new ErrorResponse(
                statusCode,
                statusText,
                message,
                details,
                LocalDateTime.now(),
                path,
                null
        );
    }

    /**
     * Validation errors (multiple field errors)
     */
    public static ErrorResponse withValidationErrors(String statusCode, String statusText, String message, List<ValidationError> validationErrors, String path) {
        return new ErrorResponse(
                statusCode,
                statusText,
                message,
                null,
                LocalDateTime.now(),
                path,
                validationErrors
        );
    }
}
