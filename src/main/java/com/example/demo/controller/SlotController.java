package com.example.demo.controller;

import com.example.demo.dto.PaginationDTO;
import com.example.demo.dto.SlotResponseDTO;
import com.example.demo.service.SlotService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/slots")
public class SlotController {

    private final SlotService slotService;

    public SlotController(SlotService slotService) {
        this.slotService = slotService;
    }

    @GetMapping("/available")
    public Page<SlotResponseDTO> getAvailableSlots(@Valid @ModelAttribute PaginationDTO pagination) {
        return slotService.getAvailableSlots(pagination.getLimit(), pagination.getPage());
    }
}
