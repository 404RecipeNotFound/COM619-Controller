package org.example.com619.com619controller.service.impl;

import org.example.com619.com619controller.entity.Users;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
@SpringBootTest
@Testcontainers
public class UsersServiceIntegrationTest {

    @Autowired
    UsersService usersService;
    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer(
            "postgres:16"
    );

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @BeforeEach
    void beforeEach() {
        postgres.start();
    }

    @AfterEach
    void afterEach() {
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

    @Test
    void testValidUniqueUser(){
        //    public boolean validUniqueUser(String username){
        //        return usersRepository.findByUsername(username).isEmpty();
        //    }
        assertTrue(usersService.validUniqueUser("username"));
        Users testUser = new Users("Username", "Password", "Email");
        usersService.createUser(testUser);
        assertFalse(usersService.validUniqueUser("username"));

    }
}
