package com.bargo.user.domain;

import com.bargo.user.domain.enums.UserStatus;
import com.bargo.user.domain.exception.InvalidEmailVerificationTimeException;
import com.bargo.user.domain.vo.Email;
import org.junit.jupiter.api.Test;

import static com.bargo.user.domain.UserAccountInvariantConstant.CHANGED_AT;
import static com.bargo.user.domain.UserAccountInvariantConstant.CREATED_AT;
import static com.bargo.user.domain.UserAccountInvariantConstant.EMAIL;
import static com.bargo.user.domain.UserAccountInvariantConstant.ID;
import static com.bargo.user.domain.UserAccountInvariantConstant.NEW_EMAIL;
import static com.bargo.user.domain.UserAccountInvariantConstant.PASSWORD;
import static com.bargo.user.domain.UserAccountInvariantConstant.PHONE;
import static com.bargo.user.domain.UserAccountInvariantConstant.VERIFIED_AT;
import static com.bargo.user.domain.UserAccountInvariantConstant.createActiveAccount;
import static com.bargo.user.domain.UserAccountInvariantConstant.createPendingAccount;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserAccountEmailTest {
    @Test
    void should_activate_account_when_email_is_verified() {
        var account = createPendingAccount();
        assertEquals(UserStatus.PENDING, account.getStatus());

        account.verifyEmail(VERIFIED_AT);
        assertEquals(UserStatus.ACTIVE, account.getStatus());
    }

    @Test
    void should_record_email_verification_time() {
        var account = createPendingAccount();

        account.verifyEmail(VERIFIED_AT);

        assertEquals(VERIFIED_AT, account.getEmailVerifiedAt());
    }

    @Test
    void should_reject_verification_before_account_creation() {
        var account = createPendingAccount();
        var invalidVerificationTime = CREATED_AT.minusMillis(1);

        var exception = assertThrows(InvalidEmailVerificationTimeException.class,
                () -> account.verifyEmail(invalidVerificationTime));

        assertEquals("Email verification cannot precede account creation", exception.getMessage());
        assertEquals(UserStatus.PENDING, account.getStatus());
    }

    @Test
    void should_allow_verification_at_account_creation_time() {
        var account = createPendingAccount();

        account.verifyEmail(CREATED_AT);

        assertEquals(CREATED_AT, account.getEmailVerifiedAt());
    }

    @Test
    void should_reject_null_verification_time() {
        var account = createPendingAccount();

        assertThrows(NullPointerException.class, () -> account.verifyEmail(null));
    }

    @Test
    void should_normalize_verification_time_to_milliseconds() {
        var account = createPendingAccount();

        account.verifyEmail(VERIFIED_AT.plusNanos(123_456_789));

        assertEquals(VERIFIED_AT.plusMillis(123), account.getEmailVerifiedAt());
    }

    @Test
    void should_preserve_verification_time_when_already_verified() {
        var account = createActiveAccount();
        var originalVerificationTime = account.getEmailVerifiedAt();
        assertEquals(VERIFIED_AT, originalVerificationTime);

        account.verifyEmail(VERIFIED_AT.plusSeconds(60));

        assertEquals(UserStatus.ACTIVE, account.getStatus());
        assertEquals(originalVerificationTime, account.getEmailVerifiedAt());
    }

    @Test
    void should_change_email_when_account_is_active() {
        var account = createActiveAccount();

        account.changeEmail(NEW_EMAIL, CHANGED_AT);

        assertEquals(NEW_EMAIL, account.getEmail());
    }

    @Test
    void should_reset_verification_when_email_changes() {
        var account = createActiveAccount();
        assertEquals(UserStatus.ACTIVE, account.getStatus());

        account.changeEmail(NEW_EMAIL, CHANGED_AT);

        assertEquals(NEW_EMAIL, account.getEmail());
        assertNull(account.getEmailVerifiedAt());
        assertEquals(UserStatus.PENDING, account.getStatus());
    }

    @Test
    void should_reject_email_change_when_account_is_pending() {
        var account = createPendingAccount();

        assertThrows(IllegalStateException.class, () -> account.changeEmail(NEW_EMAIL, CHANGED_AT));
    }

    @Test
    void should_preserve_verification_when_email_is_identical() {
        var account = createActiveAccount();

        account.changeEmail(Email.create(EMAIL.getEmail()), CHANGED_AT);

        assertEquals(VERIFIED_AT, account.getEmailVerifiedAt());
    }

    @Test
    void should_reject_null_email() {
        var account = createActiveAccount();

        assertThrows(NullPointerException.class, () -> account.changeEmail(null, CHANGED_AT));
    }

    @Test
    void should_reject_null_email_change_time() {
        var account = createActiveAccount();

        assertThrows(NullPointerException.class, () -> account.changeEmail(NEW_EMAIL, null));
    }

    @Test
    void should_reject_email_change_before_account_creation() {
        var account = createActiveAccount();

        assertThrows(InvalidEmailVerificationTimeException.class,
                () -> account.changeEmail(NEW_EMAIL, CREATED_AT.minusMillis(1)));
    }

    @Test
    void should_activate_account_after_reverifying_changed_email() {
        var account = createActiveAccount();
        var reverifiedAt = CHANGED_AT.plusSeconds(60);
        account.changeEmail(NEW_EMAIL, CHANGED_AT);

        account.verifyEmail(reverifiedAt);

        assertEquals(UserStatus.ACTIVE, account.getStatus());
        assertEquals(reverifiedAt, account.getEmailVerifiedAt());
    }

    @Test
    void should_preserve_account_state_when_email_change_fails() {
        var account = createActiveAccount();

        assertThrows(InvalidEmailVerificationTimeException.class,
                () -> account.changeEmail(NEW_EMAIL, CREATED_AT.minusMillis(1)));

        assertAll(
                () -> assertEquals(ID, account.getId()),
                () -> assertEquals(EMAIL, account.getEmail()),
                () -> assertEquals(PHONE, account.getPhone()),
                () -> assertEquals(PASSWORD, account.getPasswordHash()),
                () -> assertEquals(CREATED_AT, account.getCreatedAt()),
                () -> assertEquals(UserStatus.ACTIVE, account.getStatus()),
                () -> assertEquals(VERIFIED_AT, account.getEmailVerifiedAt()));
    }
}
