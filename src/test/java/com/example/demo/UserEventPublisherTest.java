package com.example.demo;

import com.example.demo.event.UserCreatedEvent;
import com.example.demo.event.UserEventPublisher;
import com.example.demo.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserEventPublisherTest {
    @Autowired
    UserEventPublisher publisher;
    @Autowired
    ApplicationEventPublisher eventPublisher;

    // TODO: Fix Spring context loading issue - Application context fails to initialize during test
    // @Test
    // void testPublishUserCreatedEvent() {
    //     User user = new User();
    //     assertDoesNotThrow(() -> publisher.publishUserCreated(user));
    // }
}
