package com.bargo.user.domain.vo;

import com.bargo.user.domain.exception.InvalidValueObjectException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PhoneNumberTest {
    @Test
    void should_create_phone_number_from_valid_value() {
        assertEquals("+989371234567", PhoneNumber.of("+989371234567").getValue());
    }

    @Test
    void should_normalize_phone_number_to_canonical_format() {
        var expected = "+989371234567";

        assertAll(
                () -> assertEquals(expected, PhoneNumber.of("0937 123 4567").getValue()),
                () -> assertEquals(expected, PhoneNumber.of("989371234567").getValue()),
                () -> assertEquals(expected, PhoneNumber.of("9371234567").getValue()));
    }

    @Test
    void should_reject_null_phone_number() {
        assertThrows(InvalidValueObjectException.class, () -> PhoneNumber.of(null));
    }

    @Test
    void should_reject_empty_phone_number() {
        assertThrows(InvalidValueObjectException.class, () -> PhoneNumber.of(""));
    }

    @Test
    void should_reject_blank_phone_number() {
        assertThrows(InvalidValueObjectException.class, () -> PhoneNumber.of(" \t"));
    }

    @Test
    void should_reject_invalid_phone_number_format() {
        assertThrows(InvalidValueObjectException.class, () -> PhoneNumber.of("0937123456x"));
    }

    @Test
    void should_reject_phone_number_with_invalid_length() {
        assertAll(
                () -> assertThrows(InvalidValueObjectException.class, () -> PhoneNumber.of("0937123456")),
                () -> assertThrows(InvalidValueObjectException.class, () -> PhoneNumber.of("093712345678")));
    }

    @Test
    void should_reject_phone_number_with_unsupported_country_code() {
        assertThrows(InvalidValueObjectException.class, () -> PhoneNumber.of("+999371234567"));
    }

    @Test
    void should_be_equal_when_normalized_numbers_are_identical() {
        assertEquals(PhoneNumber.of("09371234567"), PhoneNumber.of("+989371234567"));
    }

    @Test
    void should_not_be_equal_when_numbers_are_different() {
        assertNotEquals(PhoneNumber.of("09371234567"), PhoneNumber.of("09371234568"));
    }

    @Test
    void should_have_equal_hash_codes_for_equal_phone_numbers() {
        assertEquals(PhoneNumber.of("09371234567").hashCode(), PhoneNumber.of("+989371234567").hashCode());
    }
}
