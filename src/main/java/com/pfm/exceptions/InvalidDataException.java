package com.pfm.exceptions;

public class InvalidDataException extends BusinessException {
    public InvalidDataException(String message) {
        super("INVALID_DATA_EXCEPTION", message);
    }
}
