package com.bargo.user.domain;

import com.bargo.user.domain.enums.UserStatus;
import com.bargo.user.domain.exception.InvalidEmailVerificationTimeException;
import com.bargo.user.domain.model.UserAccount;
import org.junit.jupiter.api.Test;

import static com.bargo.user.domain.UserAccountInvariantConstant.CREATED_AT;
import static com.bargo.user.domain.UserAccountInvariantConstant.EMAIL;
import static com.bargo.user.domain.UserAccountInvariantConstant.ID;
import static com.bargo.user.domain.UserAccountInvariantConstant.PASSWORD;
import static com.bargo.user.domain.UserAccountInvariantConstant.PHONE;
import static com.bargo.user.domain.UserAccountInvariantConstant.VERIFIED_AT;
import static com.bargo.user.domain.UserAccountInvariantConstant.createActiveAccount;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserAccountRestorationTest {
    @Test
    void should_restore_pending_account() {
        var account = UserAccount.restore(ID, EMAIL, PHONE, PASSWORD, CREATED_AT, null);

        assertEquals(UserStatus.PENDING, account.getStatus());
        assertNull(account.getEmailVerifiedAt());
    }

    @Test
    void should_restore_active_account() {
        assertEquals(UserStatus.ACTIVE, createActiveAccount().getStatus());
    }

    @Test
    void should_preserve_original_account_values() {
        var account = createActiveAccount();

        assertAll(
                () -> assertEquals(ID, account.getId()),
                () -> assertEquals(EMAIL, account.getEmail()),
                () -> assertEquals(PHONE, account.getPhone()),
                () -> assertEquals(PASSWORD, account.getPasswordHash()));
    }

    @Test
    void should_preserve_original_creation_time() {
        assertEquals(CREATED_AT, createActiveAccount().getCreatedAt());
    }

    @Test
    void should_preserve_original_verification_time() {
        assertEquals(VERIFIED_AT, createActiveAccount().getEmailVerifiedAt());
    }

    @Test
    void should_normalize_restored_timestamps_to_milliseconds() {
        var account = UserAccount.restore(ID, EMAIL, PHONE, PASSWORD,
                CREATED_AT.plusNanos(123_456_789), VERIFIED_AT.plusNanos(987_654_321));

        assertEquals(CREATED_AT.plusMillis(123), account.getCreatedAt());
        assertEquals(VERIFIED_AT.plusMillis(987), account.getEmailVerifiedAt());
    }

    @Test
    void should_reject_verification_before_account_creation() {
        assertThrows(InvalidEmailVerificationTimeException.class,
                () -> UserAccount.restore(ID, EMAIL, PHONE, PASSWORD, CREATED_AT, CREATED_AT.minusMillis(1)));
    }

    @Test
    void should_reject_null_required_fields() {
        assertAll(
                () -> assertThrows(NullPointerException.class,
                        () -> UserAccount.restore(null, EMAIL, PHONE, PASSWORD, CREATED_AT, VERIFIED_AT)),
                () -> assertThrows(NullPointerException.class,
                        () -> UserAccount.restore(ID, null, PHONE, PASSWORD, CREATED_AT, VERIFIED_AT)),
                () -> assertThrows(NullPointerException.class,
                        () -> UserAccount.restore(ID, EMAIL, null, PASSWORD, CREATED_AT, VERIFIED_AT)),
                () -> assertThrows(NullPointerException.class,
                        () -> UserAccount.restore(ID, EMAIL, PHONE, null, CREATED_AT, VERIFIED_AT)),
                () -> assertThrows(NullPointerException.class,
                        () -> UserAccount.restore(ID, EMAIL, PHONE, PASSWORD, null, VERIFIED_AT)));
    }
}
