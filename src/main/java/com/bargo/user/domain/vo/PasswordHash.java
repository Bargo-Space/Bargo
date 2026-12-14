package com.bargo.user.domain.vo;

import com.bargo.user.domain.exception.InvalidValueObjectException;

public final class PasswordHash {
    private final String value;

    private PasswordHash(String value) {
        this.value = value;
    }

    public static PasswordHash create(String encodedPassword) {
        return new PasswordHash(encodedPassword);
    }

    private static void validate(String value) {
        switch (value) {
            case null ->
                    throw new InvalidValueObjectException(
                            "Password hash must not be null"
                    );

            case String v when v.isBlank() ->
                    throw new InvalidValueObjectException(
                            "Password hash must not be blank"
                    );

            case String v when v.chars().anyMatch(Character::isWhitespace) ->
                    throw new InvalidValueObjectException(
                            "Password hash must not contain whitespace"
                    );

            default -> {}
        }
    }

    public String getValue() {
        return value;
    }
}
