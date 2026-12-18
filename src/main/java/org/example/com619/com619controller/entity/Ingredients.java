package org.example.com619.com619controller.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/** Ingredient catalog entry that can be used in recipes. */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Entity
@Table(name = "ingredients", schema = "recipe")
public class Ingredients extends UuidEntity {

    /** Database-generated primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /** Ingredient name shown to users. */
    @Column(name = "name", length = 255, nullable = false)
    private String name;

    /** Optional description of the ingredient. */
    @Column(name = "description", columnDefinition = "TEXT", nullable = true)
    private String description;

}
