package com.example.demo.service;

import com.example.demo.dto.SlotResponseDTO;
import com.example.demo.integration.TestDataFactory;
import com.example.demo.mapper.SlotMapper;
import com.example.demo.model.AvailableSlot;
import com.example.demo.repository.AvailableSlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SlotServiceTest {

    @Mock
    private AvailableSlotRepository availableSlotRepository;

    @Mock
    private SlotMapper slotMapper;

    @InjectMocks
    private SlotService slotService;

    private AvailableSlot slot1;
    private AvailableSlot slot2;

    private SlotResponseDTO slotDto1;
    private SlotResponseDTO slotDto2;

    @BeforeEach
    void setUp() {
        slot1 = TestDataFactory.createSlot(
                LocalDateTime.of(2025, 9, 11, 10, 0),
                LocalDateTime.of(2025, 9, 11, 11, 0),
                false);
        slot2 = TestDataFactory.createSlot(
                LocalDateTime.of(2025, 9, 11, 9, 0),
                LocalDateTime.of(2025, 9, 11, 10, 0),
                false);

        slotDto1 = new SlotResponseDTO(slot1.getId(), slot1.getStartTime(), slot1.getEndTime());
        slotDto2 = new SlotResponseDTO(slot2.getId(), slot2.getStartTime(), slot2.getEndTime());
    }

    @Test
    void getAvailableSlots_success() {
        Page<AvailableSlot> page = new PageImpl<>(Arrays.asList(slot1, slot2));

        when(availableSlotRepository.findByIsReservedFalse(any(Pageable.class)))
                .thenReturn(page);

        when(slotMapper.toDto(slot1)).thenReturn(slotDto1);
        when(slotMapper.toDto(slot2)).thenReturn(slotDto2);

        // service expects (page, limit)
        Page<SlotResponseDTO> result = slotService.getAvailableSlots(1, 2);

        assertEquals(2, result.getContent().size());
        assertEquals(slotDto1.getId(), result.getContent().get(0).getId());
        assertEquals(slotDto2.getId(), result.getContent().get(1).getId());

        verify(availableSlotRepository).findByIsReservedFalse(any(Pageable.class));
        verify(slotMapper).toDto(slot1);
        verify(slotMapper).toDto(slot2);
    }

    @Test
    void getAvailableSlots_emptyPage() {
        Page<AvailableSlot> emptyPage = new PageImpl<>(Collections.emptyList());
        when(availableSlotRepository.findByIsReservedFalse(any(Pageable.class)))
                .thenReturn(emptyPage);

        Page<SlotResponseDTO> result = slotService.getAvailableSlots(1, 5);

        assertTrue(result.getContent().isEmpty());
    }
}
