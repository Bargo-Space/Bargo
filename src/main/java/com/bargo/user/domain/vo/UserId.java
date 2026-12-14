package com.bargo.user.domain.vo;

import com.bargo.user.domain.exception.InvalidValueObjectException;

import java.util.UUID;

public record UserId(UUID value) {
    private static final UUID NIL = new UUID(0L, 0L);

    public UserId {
        if (value == null) {
            throw new InvalidValueObjectException("UserId requires a non-null UUID");
        }

        if (NIL.equals(value)) {
            throw new InvalidValueObjectException(
                    "Nil UUID is not a valid user identifier"
            );
        }

        if (value.variant() != 2) {
            throw new InvalidValueObjectException(
                    "UserId requires an RFC 9562 compliant UUID variant"
            );
        }
    }

    public static UserId generate() {
        return new UserId(UUID.randomUUID());
    }

    public static UserId from(String rawValue) {
        if (rawValue == null) {
            throw new InvalidValueObjectException("UserId requires a non-null UUID");
        }

        UUID value;
        try {
            value = UUID.fromString(rawValue);
        } catch (IllegalArgumentException ex) {
            // The parser's exception message can contain the raw input.
            throw new InvalidValueObjectException("UserId has an invalid UUID format");
        }
        return new UserId(value);
    }
}
