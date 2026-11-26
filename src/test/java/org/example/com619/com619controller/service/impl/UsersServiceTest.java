package org.example.com619.com619controller.service.impl;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.UsersRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UsersServiceTest {

    @Test
    void newUsersReceiveDistinctUuidsAndDatabaseGeneratedIds() {
        Users firstUser = new Users();
        Users secondUser = new Users();

        assertNull(firstUser.getId());
        assertNotNull(firstUser.getUuid());
        assertNotEquals(firstUser.getUuid(), secondUser.getUuid());
    }

    @Test
    void createUserStoresEncodedPassword() {
        UsersRepository usersRepository = mock(UsersRepository.class);
        var passwordEncoder = new BCryptPasswordEncoder();
        var usersService = new UsersService(
                usersRepository, new SimpleMeterRegistry(), passwordEncoder);
        when(usersRepository.save(any(Users.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Users user = new Users();
        user.setUsername("recipe-user");
        user.setPassword("StrongPass1");
        user.setEmail("recipe-user@example.test");

        Users savedUser = usersService.createUser(user);

        assertNotEquals("StrongPass1", savedUser.getPassword());
        assertTrue(passwordEncoder.matches("StrongPass1", savedUser.getPassword()));
    }
}
