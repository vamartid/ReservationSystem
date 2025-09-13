package com.example.demo.repository;

import com.example.demo.integration.TestDataFactory;
import com.example.demo.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void testSaveAndFindUser() {
        User user = TestDataFactory.createUser("alice_");
        // Save user
        User savedUser = userRepository.save(user);

        // Retrieve
        User found = userRepository.findById(savedUser.getId()).orElseThrow();

        // Assertions
        assertEquals(savedUser.getUsername(), found.getUsername());
        assertEquals(savedUser.getEmail(), found.getEmail());
        assertEquals(savedUser.getPassword(), found.getPassword());
    }
}
