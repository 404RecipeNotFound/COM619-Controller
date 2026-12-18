package org.example.com619.com619controller.service.impl;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.UsersRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Supplier;

/** Provides user lookup and account creation operations. */
@Service
public class UsersService {
    /** Local registry retained by this service. */
    SimpleMeterRegistry registry = new SimpleMeterRegistry();
    /** Timer used to record user creation duration. */
    private final Timer createUserDurationTimer;
    /** Timer used to record listing users duration. */
    private final Timer findAllUsersDurationTimer;
    /** Counter for successfully created users. */
    private final Counter createdUsersCounter;
    /** Counter for successful requests to list users. */
    private final Counter findAllUsersCounter;
    /** Repository used to load and persist user accounts. */
    private final UsersRepository usersRepository;
    /** Encoder used to hash passwords before persistence. */
    private final PasswordEncoder passwordEncoder;
    /**
     * Creates the service with user storage, metrics, and password hashing dependencies.
     *
     * @param usersRepository repository used to load and save users
     * @param registry metrics registry used to record user operation metrics
     * @param passwordEncoder encoder used to hash account passwords
     */
    public UsersService(UsersRepository usersRepository, MeterRegistry registry, PasswordEncoder passwordEncoder) {
        this.usersRepository = usersRepository;
        this.createUserDurationTimer = registry.timer("create.user.duration");
        this.findAllUsersDurationTimer = registry.timer("find.all.users.duration");
        this.createdUsersCounter = registry.counter("create.user.count");
        this.findAllUsersCounter = registry.counter("find.all.users.count");
        this.passwordEncoder = passwordEncoder;
    }

    /** @return all users stored in the repository */
    public List<Users> findAll() {
        List<Users> users = findAllUsersDurationTimer.record((Supplier<List<Users>>) usersRepository::findAll);
        findAllUsersCounter.increment();
        return users;
    }

    /**
     * Hashes the user's password and persists the account while recording the operation duration.
     *
     * @param user account to create with an unhashed password
     * @return the persisted user with its encoded password
     */
    public Users createUser(Users user) {
        return createUserDurationTimer.record(() -> {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            Users createdUser = usersRepository.save(user);
            createdUsersCounter.increment();
            return createdUser;
        });
    }

}
