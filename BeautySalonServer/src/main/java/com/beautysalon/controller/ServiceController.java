
package com.beautysalon.controller;

import com.beautysalon.dto.ServiceRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.web.bind.annotation.*;

import java.sql.Statement;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final JdbcTemplate jdbcTemplate;

    public ServiceController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // READ: get all services
    @GetMapping
    public List<Map<String, Object>> getAllServices() {
        return jdbcTemplate.queryForList(
                "SELECT id, name, description, duration_minutes, price, is_active " +
                        "FROM Services WHERE is_active = TRUE ORDER BY id"
        );
    }

    // CREATE: add a new service
    @PostMapping
    public ResponseEntity<Map<String, Object>> addService(
            @Valid @RequestBody ServiceRequest request) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO Services " +
                            "(name, description, duration_minutes, price) " +
                            "VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );

            statement.setString(1, request.name());
            statement.setString(2, request.description());
            statement.setInt(3, request.durationMinutes());
            statement.setBigDecimal(4, request.price());

            return statement;
        }, keyHolder);

        long id = keyHolder.getKey().longValue();

        Map<String, Object> service = jdbcTemplate.queryForMap(
                "SELECT * FROM Services WHERE id = ?", id
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(service);
    }

    // UPDATE: edit an existing service
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateService(
            @PathVariable long id,
            @Valid @RequestBody ServiceRequest request) {

        int updated = jdbcTemplate.update(
                "UPDATE Services SET name = ?, description = ?, " +
                        "duration_minutes = ?, price = ? " +
                        "WHERE id = ? AND is_active = TRUE",
                request.name(),
                request.description(),
                request.durationMinutes(),
                request.price(),
                id
        );

        if (updated == 0) {
            return ResponseEntity.notFound().build();
        }

        Map<String, Object> service = jdbcTemplate.queryForMap(
                "SELECT * FROM Services WHERE id = ?", id
        );

        return ResponseEntity.ok(service);
    }

    // DELETE: deactivate a service
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable long id) {

        int deleted = jdbcTemplate.update(
                "UPDATE Services SET is_active = FALSE WHERE id = ?",
                id
        );

        if (deleted == 0) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
