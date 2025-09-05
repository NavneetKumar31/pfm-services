package com.pfm.exceptions;

public class BusinessException extends RuntimeException {
    private final String statusCode;

    protected BusinessException(String statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    protected BusinessException(String statusCode, String message, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }

    public String getStatusCode() {
        return statusCode;
    }
}
