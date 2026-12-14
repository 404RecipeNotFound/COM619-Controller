package org.example.com619.com619controller.config;

import org.example.com619.com619controller.repository.UsersRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Provides the application's beans config.
 */
@Configuration
public class AppConfig {
    private final UsersRepository userRepository;

    /**
     * Creates the configuration using the repository for the user's entity.
     *
     * @param userRepository repository for looking up users by email
     */
    public AppConfig(UsersRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Creates a service that loads an application user by email address.
     *
     * @return the user details service used by Spring Security
     */
    @Bean
    UserDetailsService userDetailsService() {
        return username -> userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    /**
     * Creates the BCrypt password encoder used to hash and verify passwords.
     *
     * @return a BCrypt password encoder
     */
    @Bean
    BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Exposes Spring Security's configured authentication manager.
     *
     * @param config Spring Security authentication configuration
     * @return the configured authentication manager
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) {
        return config.getAuthenticationManager();
    }

    /**
     * Creates a DAO authentication provider backed by the application user store.
     *
     * @return the provider configured with this application's user lookup and password encoder
     */
    @Bean
    AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());

        return authProvider;
    }
}
