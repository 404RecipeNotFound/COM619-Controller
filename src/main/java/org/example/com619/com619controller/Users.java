package org.example.com619.com619controller;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;


@Entity
@Table(name = "users", schema = "recipe")
public class Users {

    @Getter
    @Id
    @Column(name = "user_id",  nullable = false)
    private final UUID userId =  UUID.randomUUID();

    @Getter
    @Setter
    @Column(nullable = false)
    private String username;

    @Getter
    @Setter
    @Column(nullable = false)
    private String password;

}
