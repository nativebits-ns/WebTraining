package com.nachiket.pubsub.event;

import java.time.Instant;

public record UserRegisteredEvent(String userId, String name, String email, Instant timestamp) {
    public static final String TOPIC = "user.registered";
}
