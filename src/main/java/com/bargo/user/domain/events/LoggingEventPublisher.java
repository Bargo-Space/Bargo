package com.bargo.user.domain.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LoggingEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(LoggingEventPublisher.class);
    private LoggingEventPublisher() {}

    public static void publish(UserDomainEvent event) {
        log.info(
                "event={} userId={} occurredOn={}",
                event.getClass().getSimpleName(),
                event.userId(),
                event.occurredOn()
        );
    }
}
