package com.bargo.user.domain.vo;

import com.bargo.user.domain.exception.InvalidValueObjectException;

public final class PasswordHash {
    private final String value;

    private PasswordHash(String value) {
        validate(value);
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

    @Override
    public boolean equals(Object other) {
        return this == other
                || (other instanceof PasswordHash that && value.equals(that.value));
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
