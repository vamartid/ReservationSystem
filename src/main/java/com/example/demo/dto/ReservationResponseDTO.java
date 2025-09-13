package com.example.demo.dto;

import java.time.LocalDateTime;
public class ReservationResponseDTO {
    private Long reservationId;
    private Long userId;
    private String username;
    private Long slotId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime reservedAt;

    public ReservationResponseDTO() {}

    public ReservationResponseDTO(Long reservationId, Long userId, String username,
                                  Long slotId, LocalDateTime startTime,
                                  LocalDateTime endTime, LocalDateTime reservedAt) {
        this.reservationId = reservationId;
        this.userId = userId;
        this.username = username;
        this.slotId = slotId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reservedAt = reservedAt;
    }

    // getters
    public Long getReservationId() { return reservationId; }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public Long getSlotId() { return slotId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public LocalDateTime getReservedAt() { return reservedAt; }

    // **add setters**
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setUsername(String username) { this.username = username; }
    public void setSlotId(Long slotId) { this.slotId = slotId; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public void setReservedAt(LocalDateTime reservedAt) { this.reservedAt = reservedAt; }
}