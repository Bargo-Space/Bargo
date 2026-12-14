package com.bargo.user.domain.vo;

import com.bargo.user.domain.exception.InvalidValueObjectException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmailTest {
    @Test
    void should_create_email_from_valid_address() {
        assertEquals("first.last+tag@example.com", Email.create("first.last+tag@example.com").getEmail());
    }

    @Test
    void should_normalize_email_to_lowercase() {
        assertEquals("first.last@example.com", Email.create("FIRST.Last@EXAMPLE.COM").getEmail());
    }

    @Test
    void should_reject_null_email() {
        assertThrows(InvalidValueObjectException.class, () -> Email.create(null));
    }

    @Test
    void should_reject_empty_email() {
        assertThrows(InvalidValueObjectException.class, () -> Email.create(""));
    }

    @Test
    void should_reject_blank_email() {
        assertThrows(InvalidValueObjectException.class, () -> Email.create(" \t"));
    }

    @Test
    void should_reject_invalid_email_format() {
        assertAll(
                () -> assertThrows(InvalidValueObjectException.class, () -> Email.create("first.example.com")),
                () -> assertThrows(InvalidValueObjectException.class, () -> Email.create("first..last@example.com")),
                () -> assertThrows(InvalidValueObjectException.class, () -> Email.create("first@-example.com")));
    }

    @Test
    void should_reject_email_with_whitespace() {
        assertThrows(InvalidValueObjectException.class, () -> Email.create("first last@example.com"));
    }

    @Test
    void should_reject_email_exceeding_maximum_length() {
        var address = "a".repeat(64) + "@" + "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(62);

        assertEquals(255, address.length());
        assertThrows(InvalidValueObjectException.class, () -> Email.create(address));
    }

    @Test
    void should_accept_email_at_maximum_length() {
        var address = "a".repeat(64) + "@" + "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(61);

        assertEquals(254, address.length());
        assertEquals(address, Email.create(address).getEmail());
    }

    @Test
    void should_be_equal_when_normalized_addresses_are_identical() {
        assertEquals(Email.create("FIRST@EXAMPLE.COM"), Email.create("first@example.com"));
    }

    @Test
    void should_not_be_equal_when_addresses_are_different() {
        assertNotEquals(Email.create("first@example.com"), Email.create("second@example.com"));
    }

    @Test
    void should_have_equal_hash_codes_for_equal_emails() {
        assertEquals(Email.create("FIRST@EXAMPLE.COM").hashCode(), Email.create("first@example.com").hashCode());
    }
}
