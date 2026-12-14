package com.bargo.user.domain;

import com.bargo.user.domain.model.UserAccount;
import com.bargo.user.domain.vo.Email;
import com.bargo.user.domain.vo.PasswordHash;
import com.bargo.user.domain.vo.PhoneNumber;
import com.bargo.user.domain.vo.UserId;

import java.time.Instant;

public class UserAccountInvariantConstant {
    private UserAccountInvariantConstant() {}

    static final UserId ID = UserId.from("f1169f48-6bfc-4c94-903e-471492f9d3e2");
    static final Email EMAIL = Email.create("amirgol@gmail.com");
    static final PhoneNumber PHONE = PhoneNumber.of("09399744896");
    static final PasswordHash PASSWORD = PasswordHash.create("VeryStrongPassword");
    static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00.000Z");
    static final Instant VERIFIED_AT = CREATED_AT.plusSeconds(60);
    static final Instant CHANGED_AT = VERIFIED_AT.plusSeconds(60);
    static final Email NEW_EMAIL = Email.create("updated@example.com");
    static final PhoneNumber NEW_PHONE = PhoneNumber.of("09371234568");
    static final PasswordHash NEW_PASSWORD = PasswordHash.create("updated-encoded-hash");

    static UserAccount createPendingAccount() {
        return UserAccount.create(ID, EMAIL, PHONE, PASSWORD, CREATED_AT);
    }

    static UserAccount createActiveAccount() {
        return UserAccount.restore(ID, EMAIL, PHONE, PASSWORD, CREATED_AT, VERIFIED_AT);
    }
}
