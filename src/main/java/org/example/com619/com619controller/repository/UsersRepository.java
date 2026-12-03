package org.example.com619.com619controller.repository;

import org.example.com619.com619controller.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, Integer> {

    Optional<Users> findByUsername(String username);

    boolean existsByEmail(String email);
}
