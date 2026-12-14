package com.bargo.user.domain;

import com.bargo.user.domain.enums.UserStatus;
import com.bargo.user.domain.vo.PhoneNumber;
import org.junit.jupiter.api.Test;

import static com.bargo.user.domain.UserAccountInvariantConstant.CHANGED_AT;
import static com.bargo.user.domain.UserAccountInvariantConstant.NEW_PHONE;
import static com.bargo.user.domain.UserAccountInvariantConstant.PHONE;
import static com.bargo.user.domain.UserAccountInvariantConstant.VERIFIED_AT;
import static com.bargo.user.domain.UserAccountInvariantConstant.createActiveAccount;
import static com.bargo.user.domain.UserAccountInvariantConstant.createPendingAccount;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserAccountPhoneNumberTest {
    @Test
    void should_change_phone_number() {
        var account = createActiveAccount();

        account.changePhoneNumber(NEW_PHONE, CHANGED_AT);

        assertEquals(NEW_PHONE, account.getPhone());
    }

    @Test
    void should_preserve_phone_number_when_identical() {
        var account = createActiveAccount();

        account.changePhoneNumber(PhoneNumber.of(PHONE.getValue()), CHANGED_AT);

        assertSame(PHONE, account.getPhone());
    }

    @Test
    void should_reject_null_phone_number() {
        var account = createActiveAccount();

        assertThrows(NullPointerException.class, () -> account.changePhoneNumber(null, CHANGED_AT));
    }

    @Test
    void should_reject_null_phone_number_change_time() {
        var account = createActiveAccount();

        assertThrows(NullPointerException.class, () -> account.changePhoneNumber(NEW_PHONE, null));
    }

    @Test
    void should_allow_phone_number_change_when_account_is_pending() {
        var account = createPendingAccount();

        account.changePhoneNumber(NEW_PHONE, CHANGED_AT);

        assertEquals(NEW_PHONE, account.getPhone());
    }

    @Test
    void should_preserve_account_status_when_phone_number_changes() {
        var pending = createPendingAccount();
        var active = createActiveAccount();

        pending.changePhoneNumber(NEW_PHONE, CHANGED_AT);
        active.changePhoneNumber(NEW_PHONE, CHANGED_AT);

        assertEquals(UserStatus.PENDING, pending.getStatus());
        assertEquals(UserStatus.ACTIVE, active.getStatus());
    }

    @Test
    void should_preserve_email_verification_when_phone_number_changes() {
        var account = createActiveAccount();

        account.changePhoneNumber(NEW_PHONE, CHANGED_AT);

        assertEquals(VERIFIED_AT, account.getEmailVerifiedAt());
    }

    @Test
    void should_preserve_phone_number_when_phone_number_change_fails() {
        var account = createActiveAccount();

        assertThrows(NullPointerException.class, () -> account.changePhoneNumber(NEW_PHONE, null));

        assertEquals(PHONE, account.getPhone());
    }
}
