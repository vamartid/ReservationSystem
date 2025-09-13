package com.example.demo.service;

import com.example.demo.dto.SlotResponseDTO;
import com.example.demo.mapper.SlotMapper;
import com.example.demo.model.AvailableSlot;
import com.example.demo.repository.AvailableSlotRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SlotService {

    private final AvailableSlotRepository availableSlotRepository;
    private final SlotMapper slotMapper;

    public SlotService(AvailableSlotRepository availableSlotRepository, SlotMapper slotMapper) {
        this.availableSlotRepository = availableSlotRepository;
        this.slotMapper = slotMapper;
    }

    @Transactional(readOnly = true)
    public Page<SlotResponseDTO> getAvailableSlots(int limit, int page) {
        if (page < 1) page = 1; // 1-based page number
        if (limit < 1) limit = 10; // default page size

        Page<AvailableSlot> slotsPage = availableSlotRepository.findByIsReservedFalse(
                PageRequest.of(page - 1, limit, Sort.by("startTime").ascending())
        );

        // Use the mapper here
        return slotsPage.map(slotMapper::toDto);
    }
}
