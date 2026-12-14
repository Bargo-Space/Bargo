package com.bargo.user.domain.events;

import com.bargo.user.domain.vo.UserId;

import java.time.Instant;
import java.util.Objects;

import static com.bargo.shared.ClockExtension.instantMillis;

public record PhoneNumberChangedEvent(UserId userId, Instant occurredOn) implements UserDomainEvent {
    public PhoneNumberChangedEvent {
        Objects.requireNonNull(userId);
        occurredOn = instantMillis(Objects.requireNonNull(occurredOn));
    }
}
