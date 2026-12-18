package org.example.com619.com619controller.service.impl;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.persistence.EntityManager;
import org.example.com619.com619controller.entity.Users;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Runs account creation against a real Postgres database in a container: password hashing with the
 * real encoder, the unique email constraint, and the Micrometer metrics shown in Grafana.
 * Every test is rolled back.
 */
@SpringBootTest
@Testcontainers
@Transactional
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
    private EntityManager entityManager;

    @Test
    void createUserStoresAHashNotThePassword() {
        Users created = usersService.createUser(newUser(UUID.randomUUID() + "@example.com"));
        entityManager.flush();
        entityManager.clear();

        Users saved = entityManager.createQuery("select u from Users u where u.uuid = :uuid", Users.class)
                .setParameter("uuid", created.getUuid())
                .getSingleResult();
        assertThat(saved.getPassword()).isNotEqualTo(RAW_PASSWORD);
        assertThat(passwordEncoder.matches(RAW_PASSWORD, saved.getPassword())).isTrue();
        assertThat(passwordEncoder.matches("wrong-password", saved.getPassword())).isFalse();
        // created_at is set by Hibernate (@CreationTimestamp) and must survive the round trip.
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void secondAccountWithTheSameEmailIsRejected() {
        String email = UUID.randomUUID() + "@example.com";
        usersService.createUser(newUser(email));
        entityManager.flush();

        assertThatExceptionOfType(DataIntegrityViolationException.class)
                .isThrownBy(() -> {
                    usersService.createUser(newUser(email));
                    entityManager.flush();
                });
    }

    @Test
    void createUserRecordsTheSignUpMetrics() {
        double createdBefore = meterRegistry.counter("create.user.count").count();
        long timedBefore = meterRegistry.timer("create.user.duration").count();

        usersService.createUser(newUser(UUID.randomUUID() + "@example.com"));

        assertThat(meterRegistry.counter("create.user.count").count()).isEqualTo(createdBefore + 1);
        assertThat(meterRegistry.timer("create.user.duration").count()).isEqualTo(timedBefore + 1);
    }

    @Test
    void failedSignUpIsTimedButNotCounted() {
        String email = UUID.randomUUID() + "@example.com";
        usersService.createUser(newUser(email));
        entityManager.flush();
        double createdBefore = meterRegistry.counter("create.user.count").count();
        long timedBefore = meterRegistry.timer("create.user.duration").count();

        assertThatExceptionOfType(DataIntegrityViolationException.class)
                .isThrownBy(() -> usersService.createUser(newUser(email)));

        assertThat(meterRegistry.counter("create.user.count").count()).isEqualTo(createdBefore);
        assertThat(meterRegistry.timer("create.user.duration").count()).isEqualTo(timedBefore + 1);
    }

    @Test
    void findAllReturnsEveryUserAndRecordsTheListMetrics() {
        Users first = usersService.createUser(newUser(UUID.randomUUID() + "@example.com"));
        Users second = usersService.createUser(newUser(UUID.randomUUID() + "@example.com"));
        double listedBefore = meterRegistry.counter("find.all.users.count").count();
        long timedBefore = meterRegistry.timer("find.all.users.duration").count();

        assertThat(usersService.findAll()).extracting(Users::getUuid)
                .contains(first.getUuid(), second.getUuid());
        assertThat(meterRegistry.counter("find.all.users.count").count()).isEqualTo(listedBefore + 1);
        assertThat(meterRegistry.timer("find.all.users.duration").count()).isEqualTo(timedBefore + 1);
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
