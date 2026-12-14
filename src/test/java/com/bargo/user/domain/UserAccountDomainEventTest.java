package com.bargo.user.domain;

import com.bargo.user.domain.events.EmailChangedEvent;
import com.bargo.user.domain.events.EmailVerifiedEvent;
import com.bargo.user.domain.events.PasswordChangedEvent;
import com.bargo.user.domain.events.PhoneNumberChangedEvent;
import com.bargo.user.domain.events.UserDomainEvent;
import com.bargo.user.domain.exception.InvalidEmailVerificationTimeException;
import com.bargo.user.domain.model.UserAccount;
import com.bargo.user.domain.vo.Email;
import com.bargo.user.domain.vo.PasswordHash;
import com.bargo.user.domain.vo.PhoneNumber;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.bargo.user.domain.UserAccountInvariantConstant.CHANGED_AT;
import static com.bargo.user.domain.UserAccountInvariantConstant.CREATED_AT;
import static com.bargo.user.domain.UserAccountInvariantConstant.EMAIL;
import static com.bargo.user.domain.UserAccountInvariantConstant.ID;
import static com.bargo.user.domain.UserAccountInvariantConstant.NEW_EMAIL;
import static com.bargo.user.domain.UserAccountInvariantConstant.NEW_PASSWORD;
import static com.bargo.user.domain.UserAccountInvariantConstant.NEW_PHONE;
import static com.bargo.user.domain.UserAccountInvariantConstant.PASSWORD;
import static com.bargo.user.domain.UserAccountInvariantConstant.PHONE;
import static com.bargo.user.domain.UserAccountInvariantConstant.VERIFIED_AT;
import static com.bargo.user.domain.UserAccountInvariantConstant.createActiveAccount;
import static com.bargo.user.domain.UserAccountInvariantConstant.createPendingAccount;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserAccountDomainEventTest {
    @Test
    void should_record_email_verified_event() {
        var account = createPendingAccount();

        account.verifyEmail(VERIFIED_AT);

        assertEquals(List.of(new EmailVerifiedEvent(ID, VERIFIED_AT)), account.pullDomainEvents());
    }

    @Test
    void should_record_email_changed_event() {
        var account = createActiveAccount();

        account.changeEmail(NEW_EMAIL, CHANGED_AT);

        assertEquals(List.of(new EmailChangedEvent(ID, CHANGED_AT)), account.pullDomainEvents());
    }

    @Test
    void should_record_password_changed_event() {
        var account = createActiveAccount();

        account.changePassword(NEW_PASSWORD, CHANGED_AT);

        assertEquals(List.of(new PasswordChangedEvent(ID, CHANGED_AT)), account.pullDomainEvents());
    }

    @Test
    void should_record_phone_number_changed_event() {
        var account = createActiveAccount();

        account.changePhoneNumber(NEW_PHONE, CHANGED_AT);

        assertEquals(List.of(new PhoneNumberChangedEvent(ID, CHANGED_AT)), account.pullDomainEvents());
    }

    @Test
    void should_preserve_event_user_id() {
        var account = createPendingAccount();
        account.verifyEmail(VERIFIED_AT);

        assertEquals(ID, account.pullDomainEvents().getFirst().userId());
    }

    @Test
    void should_preserve_event_occurrence_time() {
        var account = createActiveAccount();
        account.changePassword(NEW_PASSWORD, CHANGED_AT);

        assertEquals(CHANGED_AT, account.pullDomainEvents().getFirst().occurredOn());
    }

    @Test
    void should_normalize_event_occurrence_time_to_milliseconds() {
        var account = createPendingAccount();
        var verifiedAt = VERIFIED_AT.plusNanos(123_456_789);
        var changedAt = CHANGED_AT.plusNanos(987_654_321);

        account.verifyEmail(verifiedAt);
        account.changeEmail(NEW_EMAIL, changedAt);
        account.changePassword(NEW_PASSWORD, changedAt);
        account.changePhoneNumber(NEW_PHONE, changedAt);

        assertEquals(List.of(VERIFIED_AT.plusMillis(123), CHANGED_AT.plusMillis(987),
                        CHANGED_AT.plusMillis(987), CHANGED_AT.plusMillis(987)),
                account.pullDomainEvents().stream().map(UserDomainEvent::occurredOn).toList());
    }

    @Test
    void should_preserve_domain_event_order() {
        var account = createPendingAccount();
        var phoneChangedAt = CHANGED_AT.plusSeconds(60);

        account.verifyEmail(VERIFIED_AT);
        account.changePhoneNumber(NEW_PHONE, phoneChangedAt);
        account.changePassword(NEW_PASSWORD, CHANGED_AT);
        account.changeEmail(NEW_EMAIL, CHANGED_AT);

        assertEquals(List.of(new EmailVerifiedEvent(ID, VERIFIED_AT), new PhoneNumberChangedEvent(ID, phoneChangedAt),
                new PasswordChangedEvent(ID, CHANGED_AT), new EmailChangedEvent(ID, CHANGED_AT)),
                account.pullDomainEvents());
    }

    @Test
    void should_not_record_event_when_email_is_already_verified() {
        var account = createActiveAccount();

        account.verifyEmail(CHANGED_AT);

        assertTrue(account.pullDomainEvents().isEmpty());
    }

    @Test
    void should_not_record_event_when_email_is_identical() {
        var account = createActiveAccount();

        account.changeEmail(Email.create(EMAIL.getEmail()), CHANGED_AT);

        assertTrue(account.pullDomainEvents().isEmpty());
    }

    @Test
    void should_not_record_event_when_password_hash_is_identical() {
        var account = createActiveAccount();

        account.changePassword(PasswordHash.create(PASSWORD.getValue()), CHANGED_AT);

        assertTrue(account.pullDomainEvents().isEmpty());
    }

    @Test
    void should_not_record_event_when_phone_number_is_identical() {
        var account = createActiveAccount();

        account.changePhoneNumber(PhoneNumber.of(PHONE.getValue()), CHANGED_AT);

        assertTrue(account.pullDomainEvents().isEmpty());
    }

    @Test
    void should_not_record_event_when_operation_fails() {
        var account = createPendingAccount();
        account.verifyEmail(VERIFIED_AT);

        assertThrows(InvalidEmailVerificationTimeException.class,
                () -> account.changeEmail(NEW_EMAIL, CREATED_AT.minusMillis(1)));

        assertEquals(List.of(new EmailVerifiedEvent(ID, VERIFIED_AT)), account.pullDomainEvents());
    }

    @Test
    void should_not_record_events_when_account_is_restored() {
        var pending = UserAccount.restore(ID, EMAIL, PHONE, PASSWORD, CREATED_AT, null);
        var active = createActiveAccount();

        assertTrue(pending.pullDomainEvents().isEmpty());
        assertTrue(active.pullDomainEvents().isEmpty());
    }

    @Test
    void should_return_recorded_domain_events() {
        var account = createActiveAccount();
        account.changePassword(NEW_PASSWORD, CHANGED_AT);
        account.changePhoneNumber(NEW_PHONE, CHANGED_AT);

        assertEquals(List.of(new PasswordChangedEvent(ID, CHANGED_AT), new PhoneNumberChangedEvent(ID, CHANGED_AT)),
                account.pullDomainEvents());
    }

    @Test
    void should_clear_domain_events_after_pulling() {
        var account = createPendingAccount();
        account.verifyEmail(VERIFIED_AT);

        var firstPull = account.pullDomainEvents();

        assertTrue(account.pullDomainEvents().isEmpty());
        account.changeEmail(NEW_EMAIL, CHANGED_AT);
        assertEquals(List.of(new EmailChangedEvent(ID, CHANGED_AT)), account.pullDomainEvents());
        assertEquals(List.of(new EmailVerifiedEvent(ID, VERIFIED_AT)), firstPull);
    }

    @Test
    void should_return_immutable_domain_events() {
        var account = createPendingAccount();
        account.verifyEmail(VERIFIED_AT);
        var events = account.pullDomainEvents();

        assertThrows(UnsupportedOperationException.class, () -> events.add(new EmailChangedEvent(ID, CHANGED_AT)));
        assertThrows(UnsupportedOperationException.class, () -> events.removeFirst());
    }

    @Test
    void should_return_empty_events_when_no_events_are_recorded() {
        assertTrue(createPendingAccount().pullDomainEvents().isEmpty());
    }
}
