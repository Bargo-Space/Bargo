package com.bargo.user.domain.events;

import com.bargo.user.domain.vo.UserId;

import java.time.Instant;

public sealed interface UserDomainEvent permits EmailChangedEvent, EmailVerifiedEvent, PasswordChangedEvent, PhoneNumberChangedEvent {
    UserId userId();
    Instant occurredOn();
}

