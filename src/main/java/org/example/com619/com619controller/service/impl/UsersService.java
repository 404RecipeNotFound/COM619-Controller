package org.example.com619.com619controller.service.impl;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.UsersRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/** Provides user lookup and account creation operations. */
@Service
public class UsersService {
    /** Local registry retained by this service. */
    SimpleMeterRegistry registry = new SimpleMeterRegistry();
    /** Timer used to record user creation duration. */
    private final Timer createUserDurationTimer;
    /** Repository used to load and persist user accounts. */
    private final UsersRepository usersRepository;
    /** Encoder used to hash passwords before persistence. */
    private final PasswordEncoder passwordEncoder;
    /**
     * Creates the service with user storage, metrics, and password hashing dependencies.
     *
     * @param usersRepository repository used to load and save users
     * @param registry metrics registry used to record account creation time
     * @param passwordEncoder encoder used to hash account passwords
     */
    public UsersService(UsersRepository usersRepository, MeterRegistry registry, PasswordEncoder passwordEncoder) {
        this.usersRepository = usersRepository;
        this.createUserDurationTimer = registry.timer("create.user.duration");
        this.passwordEncoder = passwordEncoder;
    }

    /** @return all users stored in the repository */
    public List<Users> findAll() {
        return usersRepository.findAll();
    }

    /**
     * Hashes the user's password and persists the account while recording the operation duration.
     *
     * @param user account to create with an unhashed password
     * @return the persisted user with its encoded password
     */
    public Users createUser(Users user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return createUserDurationTimer.record(() -> usersRepository.save(user));
    }

}
