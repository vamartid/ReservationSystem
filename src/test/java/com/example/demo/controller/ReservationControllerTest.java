package com.example.demo.controller;

import com.example.demo.dto.ReservationResponseDTO;
import com.example.demo.integration.TestDataFactory;
import com.example.demo.model.AvailableSlot;
import com.example.demo.model.Reservation;
import com.example.demo.model.User;
import com.example.demo.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService reservationService;
    @Test
    void testGetReservations() throws Exception {
        // Arrange: create deterministic test data
        String username = "tester" + System.nanoTime();
        User user = TestDataFactory.createUser(username);

        AvailableSlot slot = TestDataFactory.createSlot(
                LocalDateTime.of(2025, 9, 11, 9, 0),
                LocalDateTime.of(2025, 9, 11, 10, 0),
                false
        );

        // Use hardcoded IDs for DTO (since we are mocking service)
        long reservationId = 100L;
        long userId = 1L;
        long slotId = 10L;

        ReservationResponseDTO reservationDTO = new ReservationResponseDTO(
                reservationId,
                userId,
                user.getUsername(),
                slotId,
                slot.getStartTime(),
                slot.getEndTime(),
                LocalDateTime.now()
        );

        Page<ReservationResponseDTO> page = new PageImpl<>(Arrays.asList(reservationDTO), PageRequest.of(0, 10), 1);

        Mockito.when(reservationService.getReservations(anyInt(), anyInt())).thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/reservations")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].reservationId").value(reservationId))
                .andExpect(jsonPath("$.content[0].userId").value(userId))
                .andExpect(jsonPath("$.content[0].slotId").value(slotId))
                .andExpect(jsonPath("$.content[0].username").value(user.getUsername()));
    }
}
