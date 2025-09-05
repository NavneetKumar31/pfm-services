package com.pfm.exceptions;

import com.pfm.dtos.ApiResponse;
import com.pfm.dtos.ResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handle specific resource not found exception
     * HTTP 404 - Not Found
     */
    @ExceptionHandler(ResourceNotFound.class)
    public ResponseEntity<ApiResponse<?>> handleResourceNotFoundException(ResourceNotFound ex, HttpServletRequest request) {
        logger.error("[RESOURCE_NOT_FOUND_EXCEPTION]: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseBuilder.error(
                        HttpStatus.NOT_FOUND.value(),
                        "RESOURCE_NOT_FOUND_EXCEPTION",
                        ex.getMessage()
                ));
    }

    /**
     * Handle invalid transaction data
     * HTTP 400 - Bad Request
     */
    @ExceptionHandler(InvalidDataException.class)
    public ResponseEntity<ApiResponse<?>> handleInvalidTransaction(
            InvalidDataException ex,
            HttpServletRequest request) {

        logger.error("[INVALID_DATA_EXCEPTION]: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseBuilder.error(
                        HttpStatus.BAD_REQUEST.value(),
                        "INVALID_DATA_EXCEPTION",
                        ex.getMessage()
                ));
    }

    /**
     * Handle validation errors (from @Valid annotations)
     * HTTP 400 - Bad Request
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidationErrors(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        logger.error("[NOT_VALID_EXCEPTION]: {}", request.getRequestURI());

        List<ValidationError> validationErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new ValidationError(
                        error.getField(),
                        error.getRejectedValue(),
                        error.getDefaultMessage()
                ))
                .collect(Collectors.toList());

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseBuilder.validationError(
                        HttpStatus.BAD_REQUEST.value(),
                        "NOT_VALID_EXCEPTION",
                        ex.getMessage(),
                        validationErrors
                ));
    }

    /**
     * Handle method argument type mismatch (e.g., string instead of number)
     * HTTP 400 - Bad Request
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<?>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        logger.warn("[ARGUMENT_TYPE_MISMATCH_EXCEPTION]: {}", ex.getName());

        String message = String.format("Invalid value '%s' for parameter '%s'. Expected type: %s",
                ex.getValue(), ex.getName(), ex.getRequiredType().getSimpleName());

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseBuilder.error(
                        HttpStatus.BAD_REQUEST.value(),
                        "ARGUMENT_TYPE_MISMATCH_EXCEPTION",
                        message
                ));
    }

    /**
     * Handle all business exceptions
     * HTTP 400 - Bad Request (default for business logic errors)
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<?>> handleBusinessException(
            BusinessException ex,
            HttpServletRequest request) {

        logger.warn("[BUSINESS_EXCEPTION]: {} - {}", ex.getStatusCode(), ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseBuilder.error(
                        HttpStatus.BAD_REQUEST.value(),
                        "BUSINESS_EXCEPTION",
                        ex.getMessage()));
    }

    /**
     * Handle illegal argument exceptions
     * HTTP 400 - Bad Request
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<?>> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        logger.error("[ILLEGAL_ARGUMENT_EXCEPTION]: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseBuilder.error(
                        HttpStatus.BAD_REQUEST.value(),
                        "ILLEGAL_ARGUMENT_EXCEPTION",
                        ex.getMessage()));
    }

    /**
     * Handle illegal argument exceptions
     * HTTP 400 - Bad Request
     */
    @ExceptionHandler(DbAccessException.class)
    public ResponseEntity<ApiResponse<?>> handleDbAccessException(
            DbAccessException ex,
            HttpServletRequest request) {

        logger.error("[DB_ACCESS_EXCEPTION]: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseBuilder.error(
                        HttpStatus.BAD_REQUEST.value(),
                        "DB_ACCESS_EXCEPTION",
                        ex.getMessage()));
    }

    /**
     * Handle all other unexpected exceptions
     * HTTP 500 - Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleGenericException(
            Exception ex,
            HttpServletRequest request) {

        // Log full stack trace for debugging
        logger.error("[INTERNAL_SERVER_ERROR]", ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ResponseBuilder.error(
                        HttpStatus.BAD_REQUEST.value(),
                        "INTERNAL_SERVER_ERROR",
                        "An unexpected error occurred. Please try again later."
                ));
    }
}
