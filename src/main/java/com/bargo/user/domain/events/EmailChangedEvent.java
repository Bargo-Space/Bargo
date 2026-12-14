package com.bargo.user.domain.events;



import com.bargo.user.domain.vo.UserId;

import java.time.Instant;
import java.util.Objects;

import static com.bargo.shared.ClockExtension.instantMillis;

public record EmailChangedEvent(
        UserId userId,
        Instant occurredOn
) implements UserDomainEvent {

    public EmailChangedEvent {
        Objects.requireNonNull(userId);
        occurredOn = instantMillis(Objects.requireNonNull(occurredOn));
    }
}