package com.pfm.exceptions;

public class ResourceNotFound extends BusinessException {
    public ResourceNotFound(String message) {
        super("RESOURCE_NOT_FOUND", message);
    }
}
