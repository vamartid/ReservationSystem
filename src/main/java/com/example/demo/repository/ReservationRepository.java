package com.example.demo.repository;

import com.example.demo.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // we use existsBySlotId(slotId)
    // in both ReservationService.reserveSlot()
    // and SlotService.getAvailableSlots()
    // Check if a slot is already reserved
    boolean existsBySlotId(Long slotId);

    // findBySlotId not yet used but could replace existsBySlotId()
    // if we need the full reservation info for a slot.
    // Get all reservations for a given slot
    List<Reservation> findBySlotId(Long slotId);
}
