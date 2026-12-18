package org.example.com619.com619controller.service.impl;

import io.micrometer.core.instrument.MeterRegistry;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.service.impl.live.UserProfileService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Runs account creation against a real Postgres database in a container: password hashing with the
 * real encoder, the unique email constraint, and the Micrometer metrics shown in Grafana.
 * Each test deletes the accounts it made afterwards, through UserProfileService.
 */
@SpringBootTest
@Testcontainers
class UsersServiceAccountIntegrationTest {

    private static final String RAW_PASSWORD = "Correct-Horse-9";

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UsersService usersService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private MeterRegistry meterRegistry;
    @Autowired
    private UserProfileService userProfileService;

    private final List<UUID> createdUsers = new ArrayList<>();

    @AfterEach
    void deleteCreatedUsers() {
        createdUsers.forEach(userProfileService::deleteAccount);
    }

    @Test
    void createUserStoresAHashNotThePassword() {
        Users created = createUser(UUID.randomUUID() + "@example.com");

        // Read the account back from the database rather than using the object createUser returned.
        Users saved = usersService.findAll().stream()
                .filter(user -> user.getUuid().equals(created.getUuid()))
                .findFirst()
                .orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo(RAW_PASSWORD);
        assertThat(passwordEncoder.matches(RAW_PASSWORD, saved.getPassword())).isTrue();
        assertThat(passwordEncoder.matches("wrong-password", saved.getPassword())).isFalse();
        // created_at is set by Hibernate (@CreationTimestamp) and must survive the round trip.
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void secondAccountWithTheSameEmailIsRejected() {
        String email = UUID.randomUUID() + "@example.com";
        createUser(email);
        Users duplicate = newUser(email);

        assertThatExceptionOfType(DataIntegrityViolationException.class)
                .isThrownBy(() -> usersService.createUser(duplicate));
    }

    @Test
    void createUserRecordsTheSignUpMetrics() {
        double createdBefore = meterRegistry.counter("create.user.count").count();
        long timedBefore = meterRegistry.timer("create.user.duration").count();

        createUser(UUID.randomUUID() + "@example.com");

        assertThat(meterRegistry.counter("create.user.count").count()).isEqualTo(createdBefore + 1);
        assertThat(meterRegistry.timer("create.user.duration").count()).isEqualTo(timedBefore + 1);
    }

    @Test
    void failedSignUpIsTimedButNotCounted() {
        String email = UUID.randomUUID() + "@example.com";
        createUser(email);
        Users duplicate = newUser(email);
        double createdBefore = meterRegistry.counter("create.user.count").count();
        long timedBefore = meterRegistry.timer("create.user.duration").count();

        assertThatExceptionOfType(DataIntegrityViolationException.class)
                .isThrownBy(() -> usersService.createUser(duplicate));

        assertThat(meterRegistry.counter("create.user.count").count()).isEqualTo(createdBefore);
        assertThat(meterRegistry.timer("create.user.duration").count()).isEqualTo(timedBefore + 1);
    }

    @Test
    void findAllReturnsEveryUserAndRecordsTheListMetrics() {
        Users first = createUser(UUID.randomUUID() + "@example.com");
        Users second = createUser(UUID.randomUUID() + "@example.com");
        double listedBefore = meterRegistry.counter("find.all.users.count").count();
        long timedBefore = meterRegistry.timer("find.all.users.duration").count();

        assertThat(usersService.findAll()).extracting(Users::getUuid)
                .contains(first.getUuid(), second.getUuid());
        assertThat(meterRegistry.counter("find.all.users.count").count()).isEqualTo(listedBefore + 1);
        assertThat(meterRegistry.timer("find.all.users.duration").count()).isEqualTo(timedBefore + 1);
    }

    private Users createUser(String email) {
        Users created = usersService.createUser(newUser(email));
        createdUsers.add(created.getUuid());
        return created;
    }

    private static Users newUser(String email) {
        Users user = new Users();
        user.setEmail(email);
        user.setPassword(RAW_PASSWORD);
        user.setFirstName("Test");
        user.setSurname("User");
        return user;
    }
}
