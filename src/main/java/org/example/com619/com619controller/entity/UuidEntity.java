package org.example.com619.com619controller.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.UUID;

/** Provides a stable public identifier independently of the database primary key. */
@MappedSuperclass
@Getter
@EqualsAndHashCode
public abstract class UuidEntity {

    @Column(name = "uuid", nullable = false, unique = true, updatable = false)
    private UUID uuid = UUID.randomUUID();

    @PrePersist
    private void ensureUuid() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
    }
}
