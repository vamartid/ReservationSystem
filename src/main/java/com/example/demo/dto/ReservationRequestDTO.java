package com.example.demo.dto;

public class ReservationRequestDTO {
    private Long userId;
    private Long slotId;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getSlotId() { return slotId; }
    public void setSlotId(Long slotId) { this.slotId = slotId; }
}
