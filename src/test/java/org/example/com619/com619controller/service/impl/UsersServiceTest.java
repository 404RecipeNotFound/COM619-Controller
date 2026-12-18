package org.example.com619.com619controller.service.impl;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.UsersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Unit tests with a mocked repository; UsersServiceIntegrationTest covers the real database. */
class UsersServiceTest {

    private UsersRepository usersRepository;
    private SimpleMeterRegistry registry;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private UsersService usersService;

    @BeforeEach
    void setUp() {
        usersRepository = mock(UsersRepository.class);
        registry = new SimpleMeterRegistry();
        usersService = new UsersService(usersRepository, registry, passwordEncoder);
    }

    @Test
    void createUserHashesThePasswordBeforeSaving() {
        when(usersRepository.save(any(Users.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Users user = new Users();
        user.setEmail("alice@example.com");
        user.setPassword("P@ssw0rd1");

        Users saved = usersService.createUser(user);

        verify(usersRepository).save(user);
        assertNotEquals("P@ssw0rd1", saved.getPassword());
        assertTrue(passwordEncoder.matches("P@ssw0rd1", saved.getPassword()));
    }

    @Test
    void createUserRecordsHowLongItTook() {
        when(usersRepository.save(any(Users.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Users user = new Users();
        user.setPassword("P@ssw0rd1");

        usersService.createUser(user);

        assertEquals(1, registry.timer("create.user.duration").count());
    }

    @Test
    void createUserCountsSuccessfulCreations() {
        when(usersRepository.save(any(Users.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Users user = new Users();
        user.setPassword("P@ssw0rd1");

        usersService.createUser(user);

        assertEquals(1, registry.counter("create.user.count").count());
    }

    @Test
    void findAllReturnsEveryUser() {
        List<Users> users = List.of(new Users(), new Users());
        when(usersRepository.findAll()).thenReturn(users);

        assertEquals(users, usersService.findAll());
    }

    @Test
    void findAllRecordsDurationAndCountsSuccessfulRequests() {
        when(usersRepository.findAll()).thenReturn(List.of(new Users()));

        usersService.findAll();

        assertEquals(1, registry.timer("find.all.users.duration").count());
        assertEquals(1, registry.counter("find.all.users.count").count());
    }
}
