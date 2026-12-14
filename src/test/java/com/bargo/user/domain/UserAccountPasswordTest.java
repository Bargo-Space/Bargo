package com.bargo.user.domain;

import com.bargo.user.domain.enums.UserStatus;
import com.bargo.user.domain.vo.PasswordHash;
import org.junit.jupiter.api.Test;

import static com.bargo.user.domain.UserAccountInvariantConstant.CHANGED_AT;
import static com.bargo.user.domain.UserAccountInvariantConstant.NEW_PASSWORD;
import static com.bargo.user.domain.UserAccountInvariantConstant.PASSWORD;
import static com.bargo.user.domain.UserAccountInvariantConstant.VERIFIED_AT;
import static com.bargo.user.domain.UserAccountInvariantConstant.createActiveAccount;
import static com.bargo.user.domain.UserAccountInvariantConstant.createPendingAccount;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserAccountPasswordTest {
    @Test
    void should_change_password() {
        var account = createActiveAccount();

        account.changePassword(NEW_PASSWORD, CHANGED_AT);

        assertEquals(NEW_PASSWORD, account.getPasswordHash());
    }

    @Test
    void should_preserve_password_when_hash_is_identical() {
        var account = createActiveAccount();

        account.changePassword(PasswordHash.create(PASSWORD.getValue()), CHANGED_AT);

        assertSame(PASSWORD, account.getPasswordHash());
    }

    @Test
    void should_reject_null_password_hash() {
        var account = createActiveAccount();

        assertThrows(NullPointerException.class, () -> account.changePassword(null, CHANGED_AT));
    }

    @Test
    void should_reject_null_password_change_time() {
        var account = createActiveAccount();

        assertThrows(NullPointerException.class, () -> account.changePassword(NEW_PASSWORD, null));
    }

    @Test
    void should_allow_password_change_when_account_is_pending() {
        var account = createPendingAccount();

        account.changePassword(NEW_PASSWORD, CHANGED_AT);

        assertEquals(NEW_PASSWORD, account.getPasswordHash());
    }

    @Test
    void should_preserve_account_status_when_password_changes() {
        var pending = createPendingAccount();
        var active = createActiveAccount();

        pending.changePassword(NEW_PASSWORD, CHANGED_AT);
        active.changePassword(NEW_PASSWORD, CHANGED_AT);

        assertEquals(UserStatus.PENDING, pending.getStatus());
        assertEquals(UserStatus.ACTIVE, active.getStatus());
    }

    @Test
    void should_preserve_email_verification_when_password_changes() {
        var account = createActiveAccount();

        account.changePassword(NEW_PASSWORD, CHANGED_AT);

        assertEquals(VERIFIED_AT, account.getEmailVerifiedAt());
    }

    @Test
    void should_preserve_password_when_password_change_fails() {
        var account = createActiveAccount();

        assertThrows(NullPointerException.class, () -> account.changePassword(NEW_PASSWORD, null));

        assertEquals(PASSWORD, account.getPasswordHash());
    }
}
