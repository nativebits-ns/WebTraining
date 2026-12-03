package com.nachiket.pubsub.service;

import com.nachiket.pubsub.event.UserRegisteredEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Async
    @EventListener
    public void onUserRegistered(UserRegisteredEvent event) {
        System.out.println("Sending Welcome Email to " + event.name() + " (" + event.email() + ")");
    }
}
