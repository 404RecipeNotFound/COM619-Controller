package org.example.com619.com619controller.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/** Ingredient catalog entry that can be used in recipes. */
@Data
@NoArgsConstructor
@Entity
@Table(name = "ingredients", schema = "recipe")
public class Ingredients {

    /** Database-generated primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /** Stable public identifier generated when this entity is created. */
    @Setter(AccessLevel.NONE)
    @Column(name = "uuid", nullable = false, unique = true, updatable = false)
    private UUID uuid = UUID.randomUUID();

    /** Ingredient name shown to users. */
    @Column(name = "name", length = 255, nullable = false)
    private String name;

    /** Optional description of the ingredient. */
    @Column(name = "description", columnDefinition = "TEXT", nullable = true)
    private String description;

    /** Assigns a UUID before the entity is first stored if it has none. */
    @PrePersist
    private void ensureUuid() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
    }
}
