package com.bargo.user.domain.exception;

public final class InvalidEmailVerificationTimeException extends IllegalArgumentException {
    private static final String MESSAGE = "Email verification cannot precede account creation";

    public InvalidEmailVerificationTimeException() {
        super(MESSAGE);
    }
}
