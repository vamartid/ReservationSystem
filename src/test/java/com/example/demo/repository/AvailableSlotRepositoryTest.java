package com.example.demo.repository;

import com.example.demo.integration.TestDataFactory;
import com.example.demo.model.AvailableSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import javax.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class AvailableSlotRepositoryTest {

    @Autowired
    private AvailableSlotRepository availableSlotRepository;

    @Autowired
    private EntityManager entityManager;

    private AvailableSlot slot1;
    private AvailableSlot slot2;
    private AvailableSlot slot3;

    @BeforeEach
    void setup() {
        availableSlotRepository.deleteAll();

        slot1 = TestDataFactory.createSlot(
                LocalDateTime.of(2025, 9, 11, 9, 0),
                LocalDateTime.of(2025, 9, 11, 10, 0),
                false);

        slot2 = TestDataFactory.createSlot(
                LocalDateTime.of(2025, 9, 11, 10, 0),
                LocalDateTime.of(2025, 9, 11, 11, 0),
                true);

        slot3 = TestDataFactory.createSlot(
                LocalDateTime.of(2025, 9, 11, 11, 0),
                LocalDateTime.of(2025, 9, 11, 12, 0),
                false);

        availableSlotRepository.save(slot1);
        availableSlotRepository.save(slot2);
        availableSlotRepository.save(slot3);
    }

    @Test
    void testFindByIsReservedFalse_returnsOnlyAvailableSlots_sorted() {
        Page<AvailableSlot> page = availableSlotRepository.findByIsReservedFalse(
                PageRequest.of(0, 10, Sort.by("startTime").ascending())
        );

        assertEquals(2, page.getContent().size());
        assertEquals(slot1.getStartTime(), page.getContent().get(0).getStartTime());
        assertEquals(slot3.getStartTime(), page.getContent().get(1).getStartTime());
    }

    @Test
    void testFindByIdForUpdate_returnsSlot() {
        Optional<AvailableSlot> optSlot = availableSlotRepository.findByIdForUpdate(slot1.getId());
        assertTrue(optSlot.isPresent());
        assertEquals(slot1.getId(), optSlot.get().getId());
    }

    @Test
    void testFindByIdForUpdate_notFound() {
        Optional<AvailableSlot> optSlot = availableSlotRepository.findByIdForUpdate(999L);
        assertTrue(optSlot.isEmpty());
    }
}
