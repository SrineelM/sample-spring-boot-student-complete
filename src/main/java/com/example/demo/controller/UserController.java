package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller demonstrating common REST patterns.
 * Includes a secured endpoint (method-level security) and simple create/read methods.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService svc;
    public UserController(UserService svc) { this.svc = svc; }

    @GetMapping
    public List<User> list() {
        return svc.listUsers();
    }

    @PostMapping
    public ResponseEntity<User> create(@RequestBody User u) {
        User saved = svc.createUser(u);
        return ResponseEntity.ok(saved);
    }

    // Protected endpoint using method-level security
    @GetMapping("/secure/hello")
    @PreAuthorize("hasRole('USER')")
    public String secureHello() {
        return "Hello, secure world!";
    }
}
