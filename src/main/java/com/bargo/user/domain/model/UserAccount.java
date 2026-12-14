package com.bargo.user.domain.model;

import com.bargo.user.domain.enums.UserStatus;
import com.bargo.user.domain.events.*;
import com.bargo.user.domain.exception.InvalidEmailVerificationTimeException;
import com.bargo.user.domain.vo.Email;
import com.bargo.user.domain.vo.PasswordHash;
import com.bargo.user.domain.vo.PhoneNumber;
import com.bargo.user.domain.vo.UserId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static com.bargo.shared.ClockExtension.instantMillis;


public class UserAccount {
    private static final Logger log = LoggerFactory.getLogger(UserAccount.class);

    private final UserId id;
    private final Instant createdAt;
    private final List<UserDomainEvent> domainEvents = new ArrayList<>();

    private PhoneNumber phone;
    private Email email;
    private PasswordHash passwordHash;
    private Instant emailVerifiedAt;

    private UserAccount(UserId id, Email email, PhoneNumber phone, PasswordHash passwordHash, Instant createdAt, Instant emailVerifiedAt) {
        this.id = Objects.requireNonNull(id);
        this.email = Objects.requireNonNull(email);
        this.phone = Objects.requireNonNull(phone);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.createdAt = instantMillis(Objects.requireNonNull(createdAt));
        this.emailVerifiedAt = emailVerifiedAt == null ? null : instantMillis(emailVerifiedAt);
        validateEmailVerificationTime(this.emailVerifiedAt);
    }

    public static UserAccount create(UserId id, Email email, PhoneNumber phone, PasswordHash passwordHash, Instant createdAt) {
        return new UserAccount(id, email, phone, passwordHash, createdAt, null);
    }

    public static UserAccount restore(UserId id, Email email, PhoneNumber phone, PasswordHash passwordHash, Instant createdAt, Instant emailVerifiedAt) {
        return new UserAccount(id, email, phone, passwordHash, createdAt, emailVerifiedAt);
    }

    // verifyEmail -- TDD Approach.
    public void verifyEmail(Instant verifiedAt) {
        Instant millis = instantMillis(Objects.requireNonNull(verifiedAt));
        validateEmailVerificationTime(millis);
        if (isEmailVerified()) {
            return;
        }
        this.emailVerifiedAt = millis;
        var event = new EmailVerifiedEvent(getId(), millis);
        domainEvents.add(event);
    }

    public void changePassword(PasswordHash newPassword, Instant changedAt) {
        noNullValues(newPassword, changedAt);
        if (this.passwordHash.equals(newPassword)) {
            return;
        }
        var event = new PasswordChangedEvent(getId(), changedAt);
        this.passwordHash = newPassword;
        domainEvents.add(event);
    }

    public void changePhoneNumber(PhoneNumber newPhoneNumber, Instant changedAt) {
        noNullValues(newPhoneNumber, changedAt);

        if (this.phone.equals(newPhoneNumber)) {
            return;
        }
        var event = new PhoneNumberChangedEvent(getId(), changedAt);
        this.phone = newPhoneNumber;
        domainEvents.add(event);

    }

    public void changeEmail(Email confirmedEmail, Instant confirmedAt) {
        noNullValues(confirmedEmail, confirmedAt);
        Instant verificationTime = instantMillis(Objects.requireNonNull(confirmedAt));
        validateEmailVerificationTime(verificationTime);

        if (email.equals(confirmedEmail)) {
            return;
        }

        if (!isEmailVerified()) {
            throw new IllegalStateException("Only a verified account can change its email");
        }
        var event = new EmailChangedEvent(getId(), confirmedAt);
        this.email = confirmedEmail;
        this.emailVerifiedAt = null;

        domainEvents.add(event);
    }

    public boolean isEmailVerified() {
        return this.emailVerifiedAt != null;
    }

    public List<UserDomainEvent> pullDomainEvents() {
        var events = List.copyOf(domainEvents);
        domainEvents.clear();
        return events;
    }

    public UserId getId() {
        return id;
    }
    public Email getEmail() {
        return email;
    }
    public PhoneNumber getPhone() {
        return phone;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
    public UserStatus getStatus() {
        return isEmailVerified()
                ? UserStatus.ACTIVE
                : UserStatus.PENDING;
    }
    public PasswordHash getPasswordHash() {
        return passwordHash;
    }
    public Instant getEmailVerifiedAt() {
        return emailVerifiedAt;
    }


    private void noNullValues(Object value, Instant happenedAt) {
        Objects.requireNonNull(value);
        Objects.requireNonNull(happenedAt);
    }

    private void validateEmailVerificationTime(Instant emailVerifiedAt) {
        if (emailVerifiedAt != null && emailVerifiedAt.isBefore(this.createdAt)) {
            throw new InvalidEmailVerificationTimeException();
        }
    }
}
