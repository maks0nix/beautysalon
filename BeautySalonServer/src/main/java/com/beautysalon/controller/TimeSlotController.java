
package com.beautysalon.controller;

import com.beautysalon.dto.TimeSlotRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.sql.Statement;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/time-slots")
public class TimeSlotController {

    private final JdbcTemplate jdbcTemplate;

    public TimeSlotController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // READ: get all time slots
    @GetMapping
    public List<Map<String, Object>> getAllSlots() {
        return jdbcTemplate.queryForList(
                "SELECT ts.id, ts.master_id, m.full_name AS master_name, " +
                        "ts.starts_at, ts.ends_at, " +
                        "CASE WHEN a.id IS NULL THEN TRUE ELSE FALSE END AS is_available " +
                        "FROM TimeSlots ts " +
                        "JOIN Masters m ON ts.master_id = m.id " +
                        "LEFT JOIN Appointments a ON ts.id = a.slot_id " +
                        "ORDER BY ts.starts_at"
        );
    }

    // READ: get only available future slots
    @GetMapping("/available")
    public List<Map<String, Object>> getAvailableSlots() {
        return jdbcTemplate.queryForList(
                "SELECT ts.id, ts.master_id, m.full_name AS master_name, " +
                        "ts.starts_at, ts.ends_at " +
                        "FROM TimeSlots ts " +
                        "JOIN Masters m ON ts.master_id = m.id " +
                        "LEFT JOIN Appointments a ON ts.id = a.slot_id " +
                        "WHERE a.id IS NULL " +
                        "AND m.is_active = TRUE " +
                        "AND ts.starts_at > CURRENT_TIMESTAMP " +
                        "ORDER BY ts.starts_at"
        );
    }

    // CREATE: add a new time slot
    @PostMapping
    @Transactional
    public ResponseEntity<?> addSlot(
            @Valid @RequestBody TimeSlotRequest request) {

        if (!request.endsAt().isAfter(request.startsAt())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "End time must be after start time"));
        }

        // Lock the master while checking and creating a slot
        List<Map<String, Object>> master = jdbcTemplate.queryForList(
                "SELECT id FROM Masters " +
                        "WHERE id = ? AND is_active = TRUE FOR UPDATE",
                request.masterId()
        );

        if (master.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Check for overlapping slots
        Integer overlaps = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM TimeSlots " +
                        "WHERE master_id = ? AND starts_at < ? AND ends_at > ?",
                Integer.class,
                request.masterId(),
                request.endsAt(),
                request.startsAt()
        );

        if (overlaps != null && overlaps > 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "This time overlaps with another slot"));
        }

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO TimeSlots (master_id, starts_at, ends_at) " +
                            "VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );

            statement.setLong(1, request.masterId());
            statement.setObject(2, request.startsAt());
            statement.setObject(3, request.endsAt());

            return statement;
        }, keyHolder);

        long id = keyHolder.getKey().longValue();

        Map<String, Object> slot = jdbcTemplate.queryForMap(
                "SELECT * FROM TimeSlots WHERE id = ?", id
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(slot);
    }

    // UPDATE: edit a free time slot
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updateSlot(
            @PathVariable long id,
            @Valid @RequestBody TimeSlotRequest request) {

        if (!request.endsAt().isAfter(request.startsAt())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "End time must be after start time"));
        }

        Integer slotCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM TimeSlots WHERE id = ?",
                Integer.class,
                id
        );

        if (slotCount == null || slotCount == 0) {
            return ResponseEntity.notFound().build();
        }

        // A booked slot cannot be changed
        Integer booked = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM Appointments WHERE slot_id = ?",
                Integer.class,
                id
        );

        if (booked != null && booked > 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "A booked slot cannot be edited"));
        }

        List<Map<String, Object>> master = jdbcTemplate.queryForList(
                "SELECT id FROM Masters " +
                        "WHERE id = ? AND is_active = TRUE FOR UPDATE",
                request.masterId()
        );

        if (master.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Integer overlaps = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM TimeSlots " +
                        "WHERE master_id = ? AND starts_at < ? " +
                        "AND ends_at > ? AND id <> ?",
                Integer.class,
                request.masterId(),
                request.endsAt(),
                request.startsAt(),
                id
        );

        if (overlaps != null && overlaps > 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "This time overlaps with another slot"));
        }

        jdbcTemplate.update(
                "UPDATE TimeSlots SET master_id = ?, starts_at = ?, ends_at = ? " +
                        "WHERE id = ?",
                request.masterId(),
                request.startsAt(),
                request.endsAt(),
                id
        );

        Map<String, Object> slot = jdbcTemplate.queryForMap(
                "SELECT * FROM TimeSlots WHERE id = ?", id
        );

        return ResponseEntity.ok(slot);
    }

    // DELETE: remove a free time slot
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteSlot(@PathVariable long id) {

        // Lock the slot during deletion
        List<Map<String, Object>> slots = jdbcTemplate.queryForList(
                "SELECT id FROM TimeSlots WHERE id = ? FOR UPDATE",
                id
        );

        if (slots.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Integer booked = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM Appointments WHERE slot_id = ?",
                Integer.class,
                id
        );

        if (booked != null && booked > 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "A booked slot cannot be deleted"));
        }

        jdbcTemplate.update(
                "DELETE FROM TimeSlots WHERE id = ?", id
        );

        return ResponseEntity.noContent().build();
    }
}
