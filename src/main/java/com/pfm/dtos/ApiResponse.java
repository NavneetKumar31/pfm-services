package com.pfm.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.pfm.exceptions.ValidationError;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private boolean isSuccess;
    private String message;
    private T data;
    private ApiError error;

    @Getter
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ApiError {
        private int statusCode;
        private String statusText;
        private String message;
        List<ValidationError> validationErrors;
    }
}
