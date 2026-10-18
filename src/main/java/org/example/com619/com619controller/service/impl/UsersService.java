package org.example.com619.com619controller.service.impl;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.UsersRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsersService {

    private final UsersRepository usersRepository;

    SimpleMeterRegistry registry = new SimpleMeterRegistry();
    private final Timer createUserDurationTimer;


    public UsersService(UsersRepository usersRepository, MeterRegistry registry) {
        this.usersRepository = usersRepository;
        this.createUserDurationTimer = registry.timer("create.user.duration");
    }

    public List<Users> findAll() {
        return usersRepository.findAll();
    }

    public Users createUser(Users user) {
        return createUserDurationTimer.record(() -> usersRepository.save(user));
    }
}
