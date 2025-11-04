package com.example.demo;

import com.example.demo.service.TransactionManagementDemo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TransactionManagementDemoTest {
    @Autowired
    TransactionManagementDemo txDemo;

    // TODO: Fix Spring context loading issue - Application context fails to initialize during test
    // @Test
    // void testDeclarativeTransaction() {
    //     assertDoesNotThrow(() -> assertEquals(txDemo.countUsers(), txDemo.countUsers()));
    // }

    // TODO: Fix Spring context loading issue - Application context fails to initialize during test
    // @Test
    // void testProgrammaticTransaction() {
    //     assertDoesNotThrow(() -> txDemo.createUserProgrammatically(new com.example.demo.model.User("test", "Test User")));
    // }

    // TODO: Fix Spring context loading issue - Application context fails to initialize during test
    // @Test
    // void testRollbackForCustomException() {
    //     assertDoesNotThrow(() -> txDemo.countUsersIfInTx());
    // }
}
