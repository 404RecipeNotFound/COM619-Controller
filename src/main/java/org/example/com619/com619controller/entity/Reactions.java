package org.example.com619.com619controller.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.UUID;

/** Reaction type that users can apply to a recipe. */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
@Entity
@Table(name = "reactions", schema = "recipe")
public class Reactions {

    /** Database-generated primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "id", nullable = false)
    private Long id;

    /** Stable public identifier generated when this entity is created. */
    @Setter(AccessLevel.NONE)
    @EqualsAndHashCode.Include
    @Column(name = "uuid", nullable = false, unique = true, updatable = false)
    private UUID uuid = UUID.randomUUID();

    /** Unique display name of the reaction. */
    @Column(name = "name", length = 255, nullable = false, unique = true)
    private String name;

    /** Optional description of the reaction. */
    @Column(name = "description", columnDefinition = "TEXT", nullable = true)
    private String description;

    /** Relative weighting assigned to this reaction; defaults to one. */
    @Column(name = "weighting", nullable = false)
    private Integer weighting = 1;

    /** Assigns a UUID before the entity is first stored if it has none. */
    @PrePersist
    private void ensureUuid() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
    }
}
