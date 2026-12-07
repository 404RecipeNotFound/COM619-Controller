package org.example.com619.com619controller.repository;

import org.example.com619.com619controller.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, Integer> {
//    @Query("SELECT * FROM Users u WHERE u.email = :email")
    Optional<Users> findByEmail(String email);
}
