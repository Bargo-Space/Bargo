package com.bargo.user.domain;

import com.bargo.user.domain.enums.UserStatus;
import com.bargo.user.domain.exception.InvalidEmailVerificationTimeException;
import com.bargo.user.domain.model.UserAccount;
import com.bargo.user.domain.vo.Email;
import com.bargo.user.domain.vo.PasswordHash;
import com.bargo.user.domain.vo.PhoneNumber;
import com.bargo.user.domain.vo.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

public class UserAccountInvariantTest {
    private static final UserId ID = UserId.from("f1169f48-6bfc-4c94-903e-471492f9d3e2");
    private static final Email EMAIL = Email.create("amirgol@gmail.com");
    public static final PhoneNumber PHONE = PhoneNumber.of("09399744896");
    public static final PasswordHash PASSWORD = PasswordHash.create("VeryStrongPassword");
    private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00.000Z");
    private static final Instant VERIFIED_AT = CREATED_AT.plusSeconds(60);

    @Test
    void should_create_account_with_pending_status() {
        var account = createPendingAccount();

        assertEquals(UserStatus.PENDING, account.getStatus());
        assertNull(account.getEmailVerifiedAt());
    }

    @Test
    void should_activate_account_when_email_is_verified() {
        var account = createPendingAccount();
        assertEquals(UserStatus.PENDING, account.getStatus());

        account.verifyEmail(VERIFIED_AT);
        assertEquals(UserStatus.ACTIVE, account.getStatus());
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
    void should_preserve_verification_time_when_already_verified() {
        var account = createActiveAccount();
        var originalVerificationTime = account.getEmailVerifiedAt();
        assertEquals(VERIFIED_AT, originalVerificationTime);

        account.verifyEmail(VERIFIED_AT.plusSeconds(60));

        assertEquals(UserStatus.ACTIVE, account.getStatus());
        assertEquals(originalVerificationTime, account.getEmailVerifiedAt());
    }

    @Test
    void should_reset_verification_when_email_changes() {
        var account = createActiveAccount();
        var changedAt = CREATED_AT.plusSeconds(60);
        assertEquals(UserStatus.ACTIVE, account.getStatus());

        var newEmail = Email.create("amirgolmoradi@gmail.com");

        account.changeEmail(newEmail, changedAt);

        assertEquals(newEmail, account.getEmail());
        assertNull(account.getEmailVerifiedAt());
        assertEquals(UserStatus.PENDING, account.getStatus());
    }


    private UserAccount createPendingAccount() {
        return UserAccount.create(ID, EMAIL, PHONE, PASSWORD, CREATED_AT);
    }

    private UserAccount createActiveAccount() {
        return UserAccount.restore(ID, EMAIL, PHONE, PASSWORD, CREATED_AT, VERIFIED_AT);
    }
}
