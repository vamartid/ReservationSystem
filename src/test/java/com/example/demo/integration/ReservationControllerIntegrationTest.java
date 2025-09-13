package com.example.demo.integration;

import com.example.demo.dto.ReservationResponseDTO;
import com.example.demo.model.AvailableSlot;
import com.example.demo.model.User;
import com.example.demo.repository.AvailableSlotRepository;
import com.example.demo.repository.ReservationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static com.example.demo.integration.TestDataFactory.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@Transactional // rollback after each test
class ReservationControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private AvailableSlotRepository availableSlotRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ReservationService reservationService;

    private AvailableSlot slot;
    private User user1;
    private User user2;

    @BeforeEach
    void setup() {
        // Create test data
        slot = createSlot(
                LocalDateTime.of(2025, 9, 11, 9, 0),
                LocalDateTime.of(2025, 9, 11, 10, 0),
                false);
        availableSlotRepository.save(slot);

        user1 = userRepository.save(createUser("alice"));
        user2 = userRepository.save(createUser("bob"));
    }

    @Test
    void testGetReservationsEmpty() throws Exception {
        mockMvc.perform(get("/api/reservations")
                        .param("page", "1") // 1-based now
                        .param("limit", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void testReserveSlot_success() {
        ReservationResponseDTO reservation = reservationService.reserveSlot(user1.getId(), slot.getId());

        assertNotNull(reservation.getReservationId());
        assertEquals(user1.getId(), reservation.getUserId());
        assertEquals(slot.getId(), reservation.getSlotId());

        AvailableSlot updatedSlot = availableSlotRepository.findById(slot.getId()).orElseThrow();
        assertTrue(updatedSlot.getIsReserved(), "Slot should be reserved");
    }

    @Test
    void testCancelReservation_success() {
        ReservationResponseDTO reservation = reservationService.reserveSlot(user1.getId(), slot.getId());
        reservationService.cancelReservation(reservation.getReservationId());

        assertTrue(reservationRepository.findById(reservation.getReservationId()).isEmpty(),
                "Reservation should be deleted");
        assertFalse(availableSlotRepository.findById(slot.getId()).orElseThrow().getIsReserved(),
                "Slot should be free after cancellation");
    }

    @Test
    void testGetReservations_withData() throws Exception {
        ReservationResponseDTO reservation = reservationService.reserveSlot(user1.getId(), slot.getId());
        reservationRepository.flush();
        mockMvc.perform(get("/api/reservations")
                        .param("page", "1") // 1-based
                        .param("limit", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].userId").value(user1.getId()))
                .andExpect(jsonPath("$.content[0].username").value(user1.getUsername()))
                .andExpect(jsonPath("$.content[0].slotId").value(slot.getId()))
                .andExpect(jsonPath("$.totalElements").value(1));

    }
}
