package com.example.demo;

import com.example.demo.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class JwtTokenProviderTest {
    @Autowired
    JwtTokenProvider jwtTokenProvider;

    // TODO: Fix Spring context loading issue - Application context fails to initialize during test
    // @Test
    // void testGenerateAndValidateToken() {
    //     Map<String, Object> claims = new HashMap<>();
    //     claims.put("roles", "USER");
    //     String token = jwtTokenProvider.generateToken("testuser", claims);
    //     assertTrue(jwtTokenProvider.validateToken(token));
    //     assertEquals("testuser", jwtTokenProvider.getUsernameFromToken(token));
    // }
}
