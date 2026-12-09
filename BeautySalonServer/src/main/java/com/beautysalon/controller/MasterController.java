package com.beautysalon.controller;

import com.beautysalon.dto.MasterRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.Statement;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/masters")
public class MasterController {

    private final JdbcTemplate jdbcTemplate;

    public MasterController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Public users see active masters without phone numbers.
    // Administrators also receive phone numbers for editing.
    @GetMapping
    public List<Map<String, Object>> getAllMasters(Authentication authentication) {

        boolean admin = authentication != null &&
                authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (admin) {
            return jdbcTemplate.queryForList(
                    "SELECT id, full_name, phone, is_active " +
                            "FROM Masters WHERE is_active = TRUE ORDER BY id"
            );
        }

        return jdbcTemplate.queryForList(
                "SELECT id, full_name, is_active " +
                        "FROM Masters WHERE is_active = TRUE ORDER BY id"
        );
    }

    // CREATE: add a new master
    @PostMapping
    public ResponseEntity<Map<String, Object>> addMaster(
            @Valid @RequestBody MasterRequest request) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO Masters (full_name, phone) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setString(1, request.fullName());
            statement.setString(2, request.phone());
            return statement;
        }, keyHolder);

        long id = keyHolder.getKey().longValue();

        Map<String, Object> master = jdbcTemplate.queryForMap(
                "SELECT * FROM Masters WHERE id = ?", id
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(master);
    }

    // UPDATE: edit master information
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateMaster(
            @PathVariable long id,
            @Valid @RequestBody MasterRequest request) {

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM Masters WHERE id = ?",
                Integer.class,
                id
        );

        if (count == null || count == 0) {
            return ResponseEntity.notFound().build();
        }

        jdbcTemplate.update(
                "UPDATE Masters SET full_name = ?, phone = ? WHERE id = ?",
                request.fullName(),
                request.phone(),
                id
        );

        Map<String, Object> master = jdbcTemplate.queryForMap(
                "SELECT * FROM Masters WHERE id = ?", id
        );

        return ResponseEntity.ok(master);
    }

    // DELETE: deactivate master without breaking appointment history
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMaster(@PathVariable long id) {

        int updated = jdbcTemplate.update(
                "UPDATE Masters SET is_active = FALSE " +
                        "WHERE id = ? AND is_active = TRUE",
                id
        );

        if (updated == 0) {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM Masters WHERE id = ?",
                    Integer.class,
                    id
            );

            if (count == null || count == 0) {
                return ResponseEntity.notFound().build();
            }
        }

        return ResponseEntity.noContent().build();
    }
}
