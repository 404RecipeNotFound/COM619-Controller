package org.example.com619.com619controller.repository;

import org.example.com619.com619controller.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface UsersRepository extends JpaRepository<Users, UUID> {

    @Query("SELECT COUNT(*) FROM Users u WHERE u.username = :user")
    Long uniqueUserCount(@Param("user")  String user);
}
