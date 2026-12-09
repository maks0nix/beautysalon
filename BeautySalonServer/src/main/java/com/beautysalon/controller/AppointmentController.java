
package com.beautysalon.controller;

import com.beautysalon.dto.AppointmentRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.sql.Statement;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final JdbcTemplate jdbcTemplate;

    private static final String APPOINTMENT_QUERY =
            "SELECT a.id, a.client_id, u.full_name AS client_name, " +
                    "a.slot_id, ts.starts_at, ts.ends_at, " +
                    "m.full_name AS master_name, " +
                    "a.service_id, s.name AS service_name, " +
                    "s.duration_minutes, s.price, a.created_at " +
                    "FROM Appointments a " +
                    "JOIN Users u ON a.client_id = u.id " +
                    "JOIN TimeSlots ts ON a.slot_id = ts.id " +
                    "JOIN Masters m ON ts.master_id = m.id " +
                    "JOIN Services s ON a.service_id = s.id ";

    public AppointmentController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // READ: admin sees all appointments, client sees own appointments
    @GetMapping
    public List<Map<String, Object>> getAppointments(
            Authentication authentication) {

        if (isAdmin(authentication)) {
            return jdbcTemplate.queryForList(
                    APPOINTMENT_QUERY + "ORDER BY ts.starts_at"
            );
        }

        long clientId = getUserId(authentication);

        return jdbcTemplate.queryForList(
                APPOINTMENT_QUERY +
                        "WHERE a.client_id = ? ORDER BY ts.starts_at",
                clientId
        );
    }

    // CREATE: book a free time slot
    @PostMapping
    @Transactional
    public ResponseEntity<?> createAppointment(
            @Valid @RequestBody AppointmentRequest request,
            Authentication authentication) {

        long clientId = getUserId(authentication);

        // Lock the selected time slot
        List<SlotData> slots = lockSlot(request.slotId());

        if (slots.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        SlotData slot = slots.get(0);

        if (!slot.isFuture()) {
            return error(HttpStatus.CONFLICT, "This time slot is in the past");
        }

        if (!slot.masterActive()) {
            return error(HttpStatus.CONFLICT, "Master is inactive");
        }

        // Check the selected service
        Integer serviceDuration = getActiveServiceDuration(request.serviceId());

        if (serviceDuration == null) {
            return ResponseEntity.notFound().build();
        }

        if (slot.slotMinutes() < serviceDuration) {
            return error(
                    HttpStatus.CONFLICT,
                    "Нет иди нахуй"
            );
        }

        // Check whether someone has already booked this slot
        List<Long> bookings = jdbcTemplate.query(
                "SELECT id FROM Appointments " +
                        "WHERE slot_id = ? FOR UPDATE",
                (rs, rowNum) -> rs.getLong("id"),
                request.slotId()
        );

        if (!bookings.isEmpty()) {
            return error(HttpStatus.CONFLICT, "This time slot is already booked");
        }

        // Create appointment using the authenticated user's ID
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO Appointments " +
                            "(client_id, slot_id, service_id) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );

            statement.setLong(1, clientId);
            statement.setLong(2, request.slotId());
            statement.setLong(3, request.serviceId());

            return statement;
        }, keyHolder);

        long id = keyHolder.getKey().longValue();

        Map<String, Object> appointment = jdbcTemplate.queryForMap(
                APPOINTMENT_QUERY + "WHERE a.id = ?", id
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(appointment);
    }

    // UPDATE: change service or time of an appointment
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updateAppointment(
            @PathVariable long id,
            @Valid @RequestBody AppointmentRequest request,
            Authentication authentication) {

        List<AppointmentData> appointments = jdbcTemplate.query(
                "SELECT id, client_id, slot_id FROM Appointments " +
                        "WHERE id = ? FOR UPDATE",
                (rs, rowNum) -> new AppointmentData(
                        rs.getLong("id"),
                        rs.getLong("client_id"),
                        rs.getLong("slot_id")
                ),
                id
        );

        if (appointments.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        AppointmentData old = appointments.get(0);
        long userId = getUserId(authentication);

        if (!isAdmin(authentication) && old.clientId() != userId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<SlotData> slots = lockSlot(request.slotId());

        if (slots.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        SlotData slot = slots.get(0);

        if (!slot.isFuture() || !slot.masterActive()) {
            return error(HttpStatus.CONFLICT, "Selected time slot is unavailable");
        }

        Integer serviceDuration = getActiveServiceDuration(request.serviceId());

        if (serviceDuration == null) {
            return ResponseEntity.notFound().build();
        }

        if (slot.slotMinutes() < serviceDuration) {
            return error(HttpStatus.CONFLICT, "Service duration exceeds the time slot");
        }

        List<Long> bookings = jdbcTemplate.query(
                "SELECT id FROM Appointments " +
                        "WHERE slot_id = ? AND id <> ? FOR UPDATE",
                (rs, rowNum) -> rs.getLong("id"),
                request.slotId(),
                id
        );

        if (!bookings.isEmpty()) {
            return error(HttpStatus.CONFLICT, "This time slot is already booked");
        }

        jdbcTemplate.update(
                "UPDATE Appointments SET slot_id = ?, service_id = ? WHERE id = ?",
                request.slotId(),
                request.serviceId(),
                id
        );

        Map<String, Object> updated = jdbcTemplate.queryForMap(
                APPOINTMENT_QUERY + "WHERE a.id = ?", id
        );

        return ResponseEntity.ok(updated);
    }

    // DELETE: cancel an appointment
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> cancelAppointment(
            @PathVariable long id,
            Authentication authentication) {

        List<AppointmentData> appointments = jdbcTemplate.query(
                "SELECT id, client_id, slot_id FROM Appointments " +
                        "WHERE id = ? FOR UPDATE",
                (rs, rowNum) -> new AppointmentData(
                        rs.getLong("id"),
                        rs.getLong("client_id"),
                        rs.getLong("slot_id")
                ),
                id
        );

        if (appointments.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        AppointmentData appointment = appointments.get(0);
        long userId = getUserId(authentication);

        // Clients can cancel only their own appointments
        if (!isAdmin(authentication) && appointment.clientId() != userId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        jdbcTemplate.update(
                "DELETE FROM Appointments WHERE id = ?", id
        );

        return ResponseEntity.noContent().build();
    }

    // Lock slot and get its information
    private List<SlotData> lockSlot(long slotId) {

        return jdbcTemplate.query(
                "SELECT ts.id, ts.master_id, " +
                        "ts.starts_at > CURRENT_TIMESTAMP AS is_future, " +
                        "TIMESTAMPDIFF(MINUTE, ts.starts_at, ts.ends_at) AS slot_minutes, " +
                        "m.is_active AS master_active " +
                        "FROM TimeSlots ts " +
                        "JOIN Masters m ON ts.master_id = m.id " +
                        "WHERE ts.id = ? FOR UPDATE",

                (rs, rowNum) -> new SlotData(
                        rs.getLong("id"),
                        rs.getLong("master_id"),
                        rs.getBoolean("is_future"),
                        rs.getInt("slot_minutes"),
                        rs.getBoolean("master_active")
                ),
                slotId
        );
    }

    // Get duration of an active service
    private Integer getActiveServiceDuration(long serviceId) {

        List<Integer> durations = jdbcTemplate.query(
                "SELECT duration_minutes FROM Services " +
                        "WHERE id = ? AND is_active = TRUE",
                (rs, rowNum) -> rs.getInt("duration_minutes"),
                serviceId
        );

        return durations.isEmpty() ? null : durations.get(0);
    }

    // Get ID of authenticated user
    private long getUserId(Authentication authentication) {

        return jdbcTemplate.queryForObject(
                "SELECT id FROM Users WHERE login = ?",
                Long.class,
                authentication.getName()
        );
    }

    // Check administrator role
    private boolean isAdmin(Authentication authentication) {

        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private ResponseEntity<Map<String, String>> error(
            HttpStatus status, String message) {

        return ResponseEntity.status(status)
                .body(Map.of("error", message));
    }

    private record SlotData(
            long id,
            long masterId,
            boolean isFuture,
            int slotMinutes,
            boolean masterActive
    ) {}

    private record AppointmentData(
            long id,
            long clientId,
            long slotId
    ) {}
}
