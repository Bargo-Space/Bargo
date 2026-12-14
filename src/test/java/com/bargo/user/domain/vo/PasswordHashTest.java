package com.bargo.user.domain.vo;

import com.bargo.user.domain.exception.InvalidValueObjectException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordHashTest {
    @Test
    void should_create_password_hash_from_valid_value() {
        assertEquals("encoded-hash", PasswordHash.create("encoded-hash").getValue());
    }

    @Test
    void should_reject_null_password_hash() {
        assertThrows(InvalidValueObjectException.class, () -> PasswordHash.create(null));
    }

    @Test
    void should_reject_empty_password_hash() {
        assertThrows(InvalidValueObjectException.class, () -> PasswordHash.create(""));
    }

    @Test
    void should_reject_blank_password_hash() {
        assertThrows(InvalidValueObjectException.class, () -> PasswordHash.create(" \t"));
    }

    @Test
    void should_reject_password_hash_containing_whitespace() {
        assertAll(
                () -> assertThrows(InvalidValueObjectException.class, () -> PasswordHash.create("encoded hash")),
                () -> assertThrows(InvalidValueObjectException.class, () -> PasswordHash.create("encoded\thash")));
    }

    @Test
    void should_be_equal_when_hashes_are_identical() {
        assertEquals(PasswordHash.create("encoded-hash"), PasswordHash.create("encoded-hash"));
    }

    @Test
    void should_not_be_equal_when_hashes_are_different() {
        assertNotEquals(PasswordHash.create("encoded-hash"), PasswordHash.create("other-encoded-hash"));
    }

    @Test
    void should_have_equal_hash_codes_for_equal_password_hashes() {
        assertEquals(PasswordHash.create("encoded-hash").hashCode(), PasswordHash.create("encoded-hash").hashCode());
    }
}
