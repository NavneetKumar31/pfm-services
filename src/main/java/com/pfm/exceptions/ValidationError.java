package com.pfm.exceptions;

public record ValidationError(String field, Object value, String message) {
}
