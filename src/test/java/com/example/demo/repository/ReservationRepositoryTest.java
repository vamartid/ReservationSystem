package com.example.demo.repository;

import com.example.demo.integration.TestDataFactory;
import com.example.demo.model.AvailableSlot;
import com.example.demo.model.Reservation;
import com.example.demo.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class ReservationRepositoryTest {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private AvailableSlotRepository availableSlotRepository;

    @Autowired
    private UserRepository userRepository;

    private User user;
    private AvailableSlot slot;
    private Reservation reservation;

    @BeforeEach
    void setup() {
        reservationRepository.deleteAll();
        availableSlotRepository.deleteAll();
        userRepository.deleteAll();

        user = TestDataFactory.createUser("tester");
        userRepository.save(user);

        slot = TestDataFactory.createSlot(
                LocalDateTime.of(2025, 9, 11, 9, 0),
                LocalDateTime.of(2025, 9, 11, 10, 0),
                false);
        availableSlotRepository.save(slot);

        reservation = TestDataFactory.createReservation(user, slot);
        reservationRepository.save(reservation);

        // Mark slot as reserved to simulate realistic state
        slot.setIsReserved(true);
        availableSlotRepository.save(slot);
    }

    @Test
    void testExistsBySlotId_returnsTrueIfReserved() {
        boolean exists = reservationRepository.existsBySlotId(slot.getId());
        assertTrue(exists, "Slot should exist as reserved");
    }

    @Test
    void testExistsBySlotId_returnsFalseIfNoReservation() {
        boolean exists = reservationRepository.existsBySlotId(999L); // non-existent slot
        assertFalse(exists, "Non-existent slot should return false");
    }

    @Test
    void testFindBySlotId_returnsReservationList() {
        List<Reservation> reservations = reservationRepository.findBySlotId(slot.getId());
        assertEquals(1, reservations.size());
        assertEquals(reservation.getId(), reservations.get(0).getId());
        assertEquals(user.getId(), reservations.get(0).getUser().getId());
        assertEquals(slot.getId(), reservations.get(0).getSlot().getId());
    }

    @Test
    void testFindBySlotId_returnsEmptyListIfNone() {
        List<Reservation> reservations = reservationRepository.findBySlotId(999L);
        assertTrue(reservations.isEmpty());
    }
}
