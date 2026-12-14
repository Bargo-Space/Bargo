package com.bargo.user.domain.vo;

import com.bargo.user.domain.exception.InvalidValueObjectException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserIdTest {
    private static final String VALID_ID = "019b76da-a800-7000-8000-000000000001";

    @Test
    void should_create_user_id_from_valid_uuid() {
        assertEquals(UUID.fromString(VALID_ID), UserId.from(VALID_ID).value());
    }

    @Test
    void should_generate_valid_user_id() {
        var id = UserId.generate();

        assertEquals(2, id.value().variant());
        assertNotEquals(new UUID(0, 0), id.value());
        assertEquals(id, UserId.from(id.value().toString()));
    }

    @Test
    void should_reject_null_uuid() {
        assertAll(
                () -> assertThrows(InvalidValueObjectException.class, () -> new UserId(null)),
                () -> assertThrows(InvalidValueObjectException.class, () -> UserId.from(null)));
    }

    @Test
    void should_reject_nil_uuid() {
        assertThrows(InvalidValueObjectException.class,
                () -> UserId.from("00000000-0000-0000-0000-000000000000"));
    }

    @Test
    void should_reject_invalid_uuid_format() {
        assertThrows(InvalidValueObjectException.class, () -> UserId.from("not-a-uuid"));
    }

    @Test
    void should_reject_unsupported_uuid_variant() {
        assertThrows(InvalidValueObjectException.class,
                () -> UserId.from("019b76da-a800-7000-0000-000000000001"));
    }

    @Test
    void should_be_equal_when_uuid_is_identical() {
        assertEquals(UserId.from(VALID_ID), new UserId(UUID.fromString(VALID_ID)));
    }

    @Test
    void should_not_be_equal_when_uuid_is_different() {
        assertNotEquals(UserId.from(VALID_ID), UserId.from("019b76da-a800-7000-8000-000000000002"));
    }

    @Test
    void should_have_equal_hash_codes_for_equal_user_ids() {
        assertEquals(UserId.from(VALID_ID).hashCode(), new UserId(UUID.fromString(VALID_ID)).hashCode());
    }
}
