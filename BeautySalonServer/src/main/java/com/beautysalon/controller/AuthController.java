
package com.beautysalon.controller;

import com.beautysalon.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            JdbcTemplate jdbcTemplate,
            PasswordEncoder passwordEncoder) {

        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    // REGISTER: create a new client account
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request) {

        try {
            jdbcTemplate.update(
                    "INSERT INTO Users " +
                            "(login, password_hash, full_name, phone, role) " +
                            "VALUES (?, ?, ?, ?, 'CLIENT')",

                    request.login(),
                    passwordEncoder.encode(request.password()),
                    request.fullName(),
                    request.phone()
            );

        } catch (DuplicateKeyException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "This login is already registered"));
        }

        Map<String, Object> user = jdbcTemplate.queryForMap(
                "SELECT id, login, full_name, phone, role, created_at " +
                        "FROM Users WHERE login = ?",
                request.login()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    // GET CURRENT USER
    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(
            Authentication authentication) {

        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .toList();

        return Map.of(
                "login", authentication.getName(),
                "roles", roles
        );
    }
}
