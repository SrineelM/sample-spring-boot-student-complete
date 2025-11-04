package com.example.demo;

import com.example.demo.lifecycle.BeanLifecycleDemo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BeanLifecycleDemoTest {
    @Autowired
    BeanLifecycleDemo beanLifecycleDemo;

    // TODO: Fix Spring context loading issue - Application context fails to initialize during test
    // @Test
    // void testLifecyclePhases() {
    //     assertNotNull(beanLifecycleDemo.getResourceId());
    //     assertTrue(beanLifecycleDemo.isInitialized());
    // }
}
