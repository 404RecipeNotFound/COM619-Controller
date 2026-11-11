package org.example.com619.com619controller.service.impl;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.UsersRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsersService {
    SimpleMeterRegistry registry = new SimpleMeterRegistry();
    private final Timer createUserDurationTimer;
    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;


    public UsersService(UsersRepository usersRepository, MeterRegistry registry, PasswordEncoder passwordEncoder) {
        this.usersRepository = usersRepository;
        this.createUserDurationTimer = registry.timer("create.user.duration");
        this.passwordEncoder = passwordEncoder;
    }

    public List<Users> findAll() {
        return usersRepository.findAll();
    }

    public Users createUser(Users user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return createUserDurationTimer.record(() -> usersRepository.save(user));
    }

    public boolean validUniqueUser(String username){
        return usersRepository.findByUsername(username).isEmpty();
    }

    public boolean validUniqueEmail(String email) {
        return !usersRepository.existsByEmail(email);
    }
}
