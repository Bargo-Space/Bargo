package com.bargo.user.domain;

import com.bargo.user.domain.enums.UserStatus;
import com.bargo.user.domain.model.UserAccount;
import org.junit.jupiter.api.Test;

import static com.bargo.user.domain.UserAccountInvariantConstant.CREATED_AT;
import static com.bargo.user.domain.UserAccountInvariantConstant.EMAIL;
import static com.bargo.user.domain.UserAccountInvariantConstant.ID;
import static com.bargo.user.domain.UserAccountInvariantConstant.PASSWORD;
import static com.bargo.user.domain.UserAccountInvariantConstant.PHONE;
import static com.bargo.user.domain.UserAccountInvariantConstant.createPendingAccount;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserAccountCreationTest {
    @Test
    void should_create_account_with_pending_status() {
        assertEquals(UserStatus.PENDING, createPendingAccount().getStatus());
    }

    @Test
    void should_initialize_email_verification_as_null() {
        assertNull(createPendingAccount().getEmailVerifiedAt());
    }

    @Test
    void should_initialize_account_with_provided_values() {
        var account = createPendingAccount();

        assertAll(
                () -> assertEquals(ID, account.getId()),
                () -> assertEquals(EMAIL, account.getEmail()),
                () -> assertEquals(PHONE, account.getPhone()),
                () -> assertEquals(PASSWORD, account.getPasswordHash()));
    }

    @Test
    void should_normalize_creation_time_to_milliseconds() {
        var account = UserAccount.create(ID, EMAIL, PHONE, PASSWORD, CREATED_AT.plusNanos(123_456_789));

        assertEquals(CREATED_AT.plusMillis(123), account.getCreatedAt());
    }

    @Test
    void should_reject_null_user_id() {
        assertThrows(NullPointerException.class, () -> UserAccount.create(null, EMAIL, PHONE, PASSWORD, CREATED_AT));
    }

    @Test
    void should_reject_null_email() {
        assertThrows(NullPointerException.class, () -> UserAccount.create(ID, null, PHONE, PASSWORD, CREATED_AT));
    }

    @Test
    void should_reject_null_phone_number() {
        assertThrows(NullPointerException.class, () -> UserAccount.create(ID, EMAIL, null, PASSWORD, CREATED_AT));
    }

    @Test
    void should_reject_null_password_hash() {
        assertThrows(NullPointerException.class, () -> UserAccount.create(ID, EMAIL, PHONE, null, CREATED_AT));
    }

    @Test
    void should_reject_null_creation_time() {
        assertThrows(NullPointerException.class, () -> UserAccount.create(ID, EMAIL, PHONE, PASSWORD, null));
    }
}
