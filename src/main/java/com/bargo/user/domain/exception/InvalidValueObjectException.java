package com.bargo.user.domain.exception;

public final class InvalidValueObjectException extends IllegalArgumentException {
    public InvalidValueObjectException(String message) {
        super(message);
    }
}
