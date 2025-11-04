package com.example.demo.model;

import jakarta.persistence.*;

/**
 * Simple User entity for demo purposes.
 * Shows basic JPA annotations and mapping.
 */
@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true)
    private String username;

    @Column(name = "full_name", nullable=false)
    private String fullName;

    public User() {}
    public User(String username, String fullName) {
        this.username = username;
        this.fullName = fullName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
}
