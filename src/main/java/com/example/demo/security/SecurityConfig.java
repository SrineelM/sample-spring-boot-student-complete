package com.example.demo.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

/**
 * Security configuration:
 * - In-memory users for demo
 * - Basic HTTP auth enabled for simplicity
 * - Helper method to create JWT tokens (for demo)
 */
@Configuration
public class SecurityConfig {

    // Demo secret key (do NOT use in production). Use vault or env vars in real deployments.
    public static final SecretKey SECRET = Keys.hmacShaKeyFor("demo-demo-demo-demo-demo-demo-demo-demo".getBytes());

    @Bean
    public UserDetailsService users() {
        UserDetails user = User.withUsername("student")
                .password(passwordEncoder().encode("password"))
                .roles("USER")
                .build();
        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder().encode("adminpass"))
                .roles("USER","ADMIN")
                .build();
        return new InMemoryUserDetailsManager(user, admin);
    }

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
            http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(a -> a
                    .requestMatchers("/auth/**", "/reactive/**", "/actuator/**").permitAll()
                    .anyRequest().authenticated()
                )
                .httpBasic(httpBasic -> {});
        return http.build();
    }

    // Easy helper to create a simple JWT token (demo)
    public static String createToken(String username) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(username)
                .addClaims(Map.of("roles", "USER"))
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + 1000L * 60 * 60)) // 1 hour
                .signWith(SECRET, SignatureAlgorithm.HS256)
                .compact();
    }
}
