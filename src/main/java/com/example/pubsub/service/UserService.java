package com.nachiket.pubsub.service;

import com.nachiket.pubsub.dto.RegisterRequest;
import com.nachiket.pubsub.dto.RegisterResponse;
import com.nachiket.pubsub.event.UserRegisteredEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class UserService {

    private final ApplicationEventPublisher publisher;

    public UserService(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public RegisterResponse register(RegisterRequest request) {
        String userId = UUID.randomUUID().toString();
        UserRegisteredEvent event =
                new UserRegisteredEvent(userId, request.name(), request.email(), Instant.now());

        publisher.publishEvent(event);

        return new RegisterResponse("User registered successfully", userId);
    }
}
