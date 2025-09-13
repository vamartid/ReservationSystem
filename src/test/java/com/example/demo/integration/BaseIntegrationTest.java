package com.example.demo.integration;

import com.example.demo.repository.AvailableSlotRepository;
import com.example.demo.repository.ReservationRepository;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.annotation.DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD;

@SpringBootTest(properties = {
        "spring.profiles.active=test",
        "spring.sql.init.mode=never"
})
@DirtiesContext(classMode = AFTER_EACH_TEST_METHOD)
public abstract class BaseIntegrationTest {

    @Autowired
    protected AvailableSlotRepository availableSlotRepository;

    @Autowired
    protected ReservationRepository reservationRepository;

    @Autowired
    protected UserRepository userRepository;

    /**
     * Clean the database before each test to avoid conflicts with unique constraints
     * and foreign key constraints.
     */
    @BeforeEach
    @Transactional
    void cleanDb() {
        // Delete in order respecting FK constraints: reservations first, then their dependencies
        reservationRepository.deleteAllInBatch();
        availableSlotRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();
    }
}