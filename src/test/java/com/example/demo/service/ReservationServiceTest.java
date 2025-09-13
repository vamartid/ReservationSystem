package com.example.demo.service;

import com.example.demo.dto.ReservationResponseDTO;
import com.example.demo.dto.UserResponseDTO;
import com.example.demo.exception.ReservationNotFoundException;
import com.example.demo.exception.SlotAlreadyReservedException;
import com.example.demo.exception.SlotNotFoundException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.integration.TestDataFactory;
import com.example.demo.mapper.ReservationMapper;
import com.example.demo.mapper.UserMapper;
import com.example.demo.model.AvailableSlot;
import com.example.demo.model.Reservation;
import com.example.demo.model.User;
import com.example.demo.repository.AvailableSlotRepository;
import com.example.demo.repository.ReservationRepository;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = "spring.profiles.active=test")
@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private AvailableSlotRepository slotRepository;
    @Mock
    private UserRepository userRepository;

    private ReservationMapper reservationMapper;
    private UserMapper userMapper;

    private ReservationService reservationService;

    private User user;
    private AvailableSlot slot;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        // Use real mappers
        reservationMapper = Mappers.getMapper(ReservationMapper.class);
        userMapper = Mappers.getMapper(UserMapper.class);

        reservationService = new ReservationService(reservationRepository, slotRepository, userRepository, reservationMapper);

        // Initialize test data
        user = TestDataFactory.createUser( "alice");
        slot = TestDataFactory.createSlot(
                LocalDateTime.of(2025, 9, 11, 9, 0),
                LocalDateTime.of(2025, 9, 11, 10, 0),
                false);
        reservation = TestDataFactory.createReservation(user, slot);
    }

    // ===== reserveSlot =====
    @Test
    void reserveSlot_success() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(slotRepository.findByIdForUpdate(slot.getId())).thenReturn(Optional.of(slot));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(slotRepository.save(any(AvailableSlot.class))).thenAnswer(inv -> inv.getArgument(0));

        ReservationResponseDTO dto = reservationService.reserveSlot(user.getId(), slot.getId());

        assertEquals(user.getId(), dto.getUserId());
        assertEquals(user.getUsername(), dto.getUsername());
        assertEquals(slot.getId(), dto.getSlotId());
        assertEquals(slot.getStartTime(), dto.getStartTime());
        assertEquals(slot.getEndTime(), dto.getEndTime());
        assertTrue(slot.getIsReserved());

        verify(slotRepository).save(any(AvailableSlot.class));
        verify(reservationRepository).save(any(Reservation.class));
    }
    @Test
    void reserveSlot_userNotFound_throws() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                () -> reservationService.reserveSlot(1L, 1L));

        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void reserveSlot_slotNotFound_throws() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(slotRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());

        SlotNotFoundException ex = assertThrows(SlotNotFoundException.class,
                () -> reservationService.reserveSlot(1L, 1L));

        assertEquals("Slot not found", ex.getMessage());
    }

    @Test
    void reserveSlot_slotAlreadyReserved_throws() {
        slot.setIsReserved(true);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(slotRepository.findByIdForUpdate(slot.getId())).thenReturn(Optional.of(slot));

        SlotAlreadyReservedException ex = assertThrows(SlotAlreadyReservedException.class,
                () -> reservationService.reserveSlot(user.getId(), slot.getId()));

        assertEquals("Slot is already reserved", ex.getMessage());
    }


    // ===== getReservationDetails =====
    @Test
    void getReservationDetails_success() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        ReservationResponseDTO dto = reservationService.getReservationDetails(1L);

        assertEquals(reservation.getId(), dto.getReservationId());
        assertEquals(user.getId(), dto.getUserId());
        assertEquals(slot.getId(), dto.getSlotId());
    }

    @Test
    void getReservationDetails_notFound_throws() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ReservationNotFoundException.class,
                () -> reservationService.getReservationDetails(1L));
    }

    // ===== cancelReservation =====
    @Test
    void cancelReservation_success() {
        when(reservationRepository.findById(reservation.getId())).thenReturn(Optional.of(reservation));

        reservationService.cancelReservation(reservation.getId());

        assertFalse(slot.getIsReserved());
        verify(slotRepository).save(slot);
        verify(reservationRepository).delete(reservation);
    }

    @Test
    void cancelReservation_notFound_throws() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ReservationNotFoundException.class,
                () -> reservationService.cancelReservation(1L));
    }

    // ===== getReservations =====
    @Test
    void getReservations_success() {
        Reservation res2 = TestDataFactory.createReservation(user, slot);
        Page<Reservation> page = new PageImpl<>(Arrays.asList(reservation, res2));
        when(reservationRepository.findAll(PageRequest.of(0, 2))).thenReturn(page);

        Page<ReservationResponseDTO> result = reservationService.getReservations(1, 2);

        assertEquals(2, result.getContent().size());
        List<Long> ids = result.getContent().stream()
                .map(ReservationResponseDTO::getReservationId)
                .collect(Collectors.toList());

        assertTrue(ids.containsAll(Arrays.asList(reservation.getId(), res2.getId())));
    }

    // ===== Conceptual concurrency =====
    @Test
    void reserveSlot_concurrentSimulation() throws InterruptedException {
        slot.setIsReserved(false);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(slotRepository.findByIdForUpdate(slot.getId())).thenReturn(Optional.of(slot));
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(slotRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Thread t1 = new Thread(() -> reservationService.reserveSlot(user.getId(), slot.getId()));
        Thread t2 = new Thread(() -> assertThrows(IllegalStateException.class,
                () -> reservationService.reserveSlot(user.getId(), slot.getId())));

        t1.start();
        t1.join();
        t2.start();
        t2.join();
    }
}
