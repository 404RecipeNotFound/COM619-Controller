package org.example.com619.com619controller;

import liquibase.license.User;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.service.impl.UsersService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

//@Testcontainers
//@SpringBootTest
@SpringBootTest
public class DatabaseTest {
    @Autowired
    UsersService usersService;
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            "postgres:16-alpine"
    );

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @BeforeAll
    static void beforeAll() {
        postgres.start();
    }

    @AfterAll
    static void afterAll() {
        postgres.stop();
    }

    @Test
    void getAllUsers() {
        assertTrue(usersService.findAll().isEmpty());

        Users testUser = new Users("Username", "Password", "Email");
        usersService.createUser(testUser);
        assertTrue(usersService.findAll().contains(testUser));
        assertFalse(usersService.findAll().isEmpty());
    }
}
