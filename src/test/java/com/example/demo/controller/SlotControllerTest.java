package com.example.demo.controller;

import com.example.demo.dto.SlotResponseDTO;
import com.example.demo.integration.TestDataFactory;
import com.example.demo.service.SlotService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SlotController.class)
class SlotControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SlotService slotService;

    @Test
    void testGetAvailableSlots() throws Exception {
        // Arrange: create mock data via factory
        SlotResponseDTO slot1 = TestDataFactory.createSlotDTO(
                1L,
                LocalDateTime.of(2025, 9, 11, 9, 0),
                LocalDateTime.of(2025, 9, 11, 10, 0)
        );

        SlotResponseDTO slot2 = TestDataFactory.createSlotDTO(
                2L,
                LocalDateTime.of(2025, 9, 11, 10, 0),
                LocalDateTime.of(2025, 9, 11, 11, 0)
        );

        Page<SlotResponseDTO> page = new PageImpl<>(Arrays.asList(slot1, slot2), PageRequest.of(0, 10), 2);
        Mockito.when(slotService.getAvailableSlots(anyInt(), anyInt())).thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/slots/available")
                        .param("page", "1")
                        .param("limit", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].startTime").value("2025-09-11T09:00:00"))
                .andExpect(jsonPath("$.content[1].id").value(2))
                .andExpect(jsonPath("$.content[1].startTime").value("2025-09-11T10:00:00"))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1));
    }
}
