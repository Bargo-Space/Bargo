package com.bargo.user.domain.vo;

import com.bargo.user.domain.exception.InvalidValueObjectException;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public final class Email {
    /**
     * Represents an atom as defined in RFC 5322, Section 3.2.3.
     *
     * <p>An atom consists of one or more valid {@code atext}
     * characters, excluding dots and whitespace.
     *
     * <p>Multiple atoms separated by single dots form a
     * {@code dot-atom}, such as {@code amir.golmoradi}.
     *
     * @see <a href="https://www.rfc-editor.org/rfc/rfc5322.html#section-3.2.3">
     * RFC 5322 — Atom</a>
     */
    private static final String ATOM = "[a-zA-Z0-9!#$%&'*+/=?^_`{|}~-]+";
    private static final int MAX_LENGTH = 254;
    private static final int MAX_LOCAL_LENGTH = 64;
    private static final String LOCAL_PART = ATOM + "(?:\\." + ATOM + ")*";
    private static final String DOMAIN_LABEL = "[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?";
    private static final String DOMAIN_PART = DOMAIN_LABEL + "(?:\\." + DOMAIN_LABEL + ")+";
    private static final Pattern FORMAT = Pattern.compile(LOCAL_PART + "@" + DOMAIN_PART);

    private final String email;

    private Email(String email) {
        validate(email);
        this.email = email.toLowerCase(Locale.ROOT);
    }

    public static Email create(String email) {
        return new Email(email);
    }


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Email email1 = (Email) o;
        return Objects.equals(email, email1.email);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(email);
    }


    private static void validate(String email) {
        switch (email) {
            case null -> throw new InvalidValueObjectException(
                    "Email address must not be null"
            );

            case String e when e.isBlank() -> throw new InvalidValueObjectException(
                    "Email address must not be blank"
            );

            case String e when e.length() > MAX_LENGTH -> throw new InvalidValueObjectException(
                    "Email address must not exceed 254 characters"
            );

            case String e when !FORMAT.matcher(e).matches() -> throw new InvalidValueObjectException(
                    "Email address has an invalid format"
            );

            case String e when e.indexOf('@') > MAX_LOCAL_LENGTH -> throw new InvalidValueObjectException(
                    "Email local part must not exceed 64 characters"
            );

            default -> {
            }
        }
    }

    public String getEmail() {
        return email;
    }
}
