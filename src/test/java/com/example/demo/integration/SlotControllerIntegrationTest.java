package com.example.demo.integration;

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

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.example.demo.integration.TestDataFactory.createSlot;
import static com.example.demo.integration.TestDataFactory.createUser;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class SlotControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AvailableSlotRepository availableSlotRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReservationService reservationService;

    private AvailableSlot slot1;
    private AvailableSlot slot2;
    private AvailableSlot slot3;
    private User user1;
    private User user2;

    @BeforeEach
    void setup() {
        // Create slots
        slot1 = createSlot(LocalDateTime.of(2025, 9, 11, 9, 0),
                LocalDateTime.of(2025, 9, 11, 10, 0), false);
        slot2 = createSlot(LocalDateTime.of(2025, 9, 11, 10, 0),
                LocalDateTime.of(2025, 9, 11, 11, 0), false);
        slot3 = createSlot(LocalDateTime.of(2025, 9, 11, 11, 0),
                LocalDateTime.of(2025, 9, 11, 12, 0), true); // reserved

        availableSlotRepository.save(slot1);
        availableSlotRepository.save(slot2);
        availableSlotRepository.save(slot3);

        // Create users
        user1 = createUser("alice");
        user2 = createUser("bob");
        userRepository.save(user1);
        userRepository.save(user2);
    }

    @Test
    void testGetAvailableSlots_withPaginationAndSorting() throws Exception {
        mockMvc.perform(get("/api/slots/available")
                        .param("page", "1")
                        .param("limit", "2")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                // Ascending: 09:00 comes first, then 10:00
                .andExpect(jsonPath("$.content[0].startTime").value("2025-09-11T09:00:00"))
                .andExpect(jsonPath("$.content[1].startTime").value("2025-09-11T10:00:00"))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void testConcurrentReservation_sameSlot() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        Thread t1 = new Thread(() -> reservationService.reserveSlot(user1.getId(), slot1.getId()));
        Thread t2 = new Thread(() -> {
            try {
                reservationService.reserveSlot(user2.getId(), slot1.getId());
            } catch (IllegalStateException ignored) {
            }
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        AvailableSlot dbSlot = availableSlotRepository.findById(slot1.getId()).orElseThrow();
        assert dbSlot.getIsReserved();
    }

    @Test
    void testFiltering_reservedSlotsExcluded() throws Exception {
        mockMvc.perform(get("/api/slots/available")
                        .param("page", "1")
                        .param("limit", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                // Reserved slot3 should be excluded
                .andExpect(jsonPath("$.content[*].id", not(hasItem(slot3.getId().intValue()))));
    }
}
