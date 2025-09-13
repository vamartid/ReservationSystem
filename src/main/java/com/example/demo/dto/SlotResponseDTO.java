package com.example.demo.dto;

import java.time.LocalDateTime;

public class SlotResponseDTO {
    private Long id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public SlotResponseDTO(Long id, LocalDateTime startTime, LocalDateTime endTime) {
        this.id = id;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Long getId() { return id; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
}
