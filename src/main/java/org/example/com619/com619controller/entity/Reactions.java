package org.example.com619.com619controller.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/** Reaction type that users can apply to a recipe. */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@ToString
@Entity
@Table(name = "reactions", schema = "recipe")
public class Reactions extends UuidEntity {

    /** Database-generated primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "id", nullable = false)
    private Long id;

    /** Unique display name of the reaction. */
    @Column(name = "name", length = 255, nullable = false, unique = true)
    private String name;

    /** Optional description of the reaction. */
    @Column(name = "description", columnDefinition = "TEXT", nullable = true)
    private String description;

    /** Relative weighting assigned to this reaction; defaults to one. */
    @Column(name = "weighting", nullable = false)
    private Integer weighting = 1;

}
