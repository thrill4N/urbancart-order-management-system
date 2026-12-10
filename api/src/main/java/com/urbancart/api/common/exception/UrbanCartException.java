package com.urbancart.api.common.exception;

public abstract class UrbanCartException extends RuntimeException {
    protected UrbanCartException(String message) {
        super(message);
    }
}