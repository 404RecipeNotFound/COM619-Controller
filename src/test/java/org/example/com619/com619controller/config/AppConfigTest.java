package org.example.com619.com619controller.config;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.UsersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AppConfigTest {

    private UsersRepository usersRepository;
    private UserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {
        usersRepository = mock(UsersRepository.class);
        userDetailsService = new AppConfig(usersRepository).userDetailsService();
    }

    @Test
    void loadsUserByEmail() {
        Users user = new Users();
        user.setEmail("alice@example.com");
        when(usersRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(user));

        assertSame(user, userDetailsService.loadUserByUsername("alice@example.com"));
    }

    @Test
    void unknownEmailIsNotFound() {
        when(usersRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("nobody@example.com"));
    }
}
