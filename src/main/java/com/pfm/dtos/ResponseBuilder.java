package com.pfm.dtos;

import com.pfm.exceptions.ValidationError;

import java.util.List;

public class ResponseBuilder {

    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .isSuccess(true)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(T data) {
        return success(data, "Request processed successfully");
    }

    public static ApiResponse<?> error(int statusCode, String statusText, String message) {
        return ApiResponse.builder()
                .isSuccess(false)
                .error(ApiResponse.ApiError.builder()
                        .statusCode(statusCode)
                        .statusText(statusText)
                        .message(message)
                        .build())
                .build();
    }

    public static ApiResponse<?> validationError(int statusCode, String statusText, String message, List<ValidationError> errors) {
        return ApiResponse.builder()
                .isSuccess(false)
                .error(ApiResponse.ApiError.builder()
                        .statusCode(statusCode)
                        .statusText(statusText)
                        .message(message)
                        .validationErrors(errors)
                        .build())
                .build();
    }
}
