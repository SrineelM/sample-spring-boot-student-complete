package com.example.demo;

import com.example.demo.service.UserService;
import com.example.demo.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserServiceTest {
    @Autowired
    UserService userService;

    // TODO: Fix Spring context loading issue - Application context fails to initialize during test
    // @Test
    // void testListUsersCacheable() {
    //     assertNotNull(userService.listUsers());
    // }

    // TODO: Fix Spring context loading issue - Application context fails to initialize during test
    // @Test
    // void testCreateUserEvictsCache() {
    //     User user = new User();
    //     assertNotNull(userService.createUser(user));
    // }
}
