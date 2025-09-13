package com.example.demo.integration;

import com.example.demo.dto.SlotResponseDTO;
import com.example.demo.model.AvailableSlot;
import com.example.demo.model.Reservation;
import com.example.demo.model.User;

import java.time.LocalDateTime;

public class TestDataFactory {

    /**
     * Creates a new user with a unique username and email.
     * @param baseUsername A base string for the username.
     * @return a User entity (unsaved).
     */
    public static User createUser(String baseUsername) {
        long suffix = System.nanoTime(); // ensures uniqueness
        User user = new User();
        user.setUsername(baseUsername + suffix);
        user.setEmail(baseUsername + suffix + "@example.com");
        user.setPassword("test123"); // default password
        return user;
    }

    /**
     * Creates a new available slot.
     * @param start Start time
     * @param end End time
     * @param reserved Reserved flag
     * @return AvailableSlot entity (unsaved)
     */
    public static AvailableSlot createSlot(LocalDateTime start, LocalDateTime end, boolean reserved) {
        AvailableSlot slot = new AvailableSlot();
        slot.setStartTime(start);
        slot.setEndTime(end);
        slot.setIsReserved(reserved);
        return slot;
    }

    /**
     * Creates a reservation linking a user and a slot.
     * @param user User entity (must be saved)
     * @param slot Slot entity (must be saved)
     * @return Reservation entity (unsaved)
     */
    public static Reservation createReservation(User user, AvailableSlot slot) {
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setSlot(slot);
        reservation.setReservedAt(LocalDateTime.now());
        return reservation;
    }

    /**
     * Creates a SlotResponseDTO for API response tests.
     */
    public static SlotResponseDTO createSlotDTO(Long id, LocalDateTime start, LocalDateTime end) {
        return new SlotResponseDTO(id, start, end);
    }
}
