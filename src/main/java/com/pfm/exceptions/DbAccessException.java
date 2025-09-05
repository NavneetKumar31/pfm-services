package com.pfm.exceptions;

public class DbAccessException extends BusinessException {
    public DbAccessException(String message, Throwable ex) {
        super("DB_ACCESS_EXCEPTION", message, ex);
    }
}
