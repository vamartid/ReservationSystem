package com.example.demo.service;

import com.example.demo.dto.ReservationResponseDTO;
import com.example.demo.exception.ReservationNotFoundException;
import com.example.demo.exception.SlotAlreadyReservedException;
import com.example.demo.exception.SlotNotFoundException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.mapper.ReservationMapper;
import com.example.demo.model.AvailableSlot;
import com.example.demo.model.Reservation;
import com.example.demo.model.User;
import com.example.demo.repository.AvailableSlotRepository;
import com.example.demo.repository.ReservationRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final AvailableSlotRepository slotRepository;
    private final UserRepository userRepository;
    private final ReservationMapper reservationMapper;

    public ReservationService(
            ReservationRepository reservationRepository,
            AvailableSlotRepository slotRepository,
            UserRepository userRepository,
            ReservationMapper reservationMapper
    ) {
        this.reservationRepository = reservationRepository;
        this.slotRepository = slotRepository;
        this.userRepository = userRepository;
        this.reservationMapper = reservationMapper;
    }

    @Transactional
    public ReservationResponseDTO reserveSlot(Long userId, Long slotId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        AvailableSlot slot = slotRepository.findByIdForUpdate(slotId)
                .orElseThrow(() -> new SlotNotFoundException("Slot not found"));

        if (slot.getIsReserved()) {
            throw new SlotAlreadyReservedException(); // <-- updated
        }

        slot.setIsReserved(true);
        slotRepository.save(slot);

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setSlot(slot);
        reservation.setReservedAt(java.time.LocalDateTime.now());

        Reservation saved = reservationRepository.save(reservation);
        return reservationMapper.toDto(saved); // <-- use mapper
    }

    @Transactional(readOnly = true)
    public ReservationResponseDTO getReservationDetails(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found"));
        return reservationMapper.toDto(reservation); // <-- use mapper
    }

    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found"));
        AvailableSlot slot = reservation.getSlot();
        slot.setIsReserved(false);
        slotRepository.save(slot);
        reservationRepository.delete(reservation);
    }

    @Transactional(readOnly = true)
    public Page<ReservationResponseDTO> getReservations(int page, int limit) {
        if (page < 1) page = 1;
        if (limit < 1) limit = 10;
        Page<Reservation> reservations = reservationRepository.findAll(PageRequest.of(page - 1, limit));
        return reservations.map(reservationMapper::toDto); // <-- map all entities
    }
}
