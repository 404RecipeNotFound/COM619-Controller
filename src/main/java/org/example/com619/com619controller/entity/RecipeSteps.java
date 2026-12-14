package org.example.com619.com619controller.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.UUID;

/** Ordered instruction step belonging to a recipe. */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "recipe")
@Entity
@Table(
        name = "recipe_steps",
        schema = "recipe",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_recipe_steps_recipe_order",
                        columnNames = {"recipe_id", "order_id"}
                )
        }
)
public class RecipeSteps {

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

    /** Recipe that contains this step. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipes recipe;

    /** Instruction text for this step. */
    @Column(name = "instruction", columnDefinition = "TEXT", nullable = false)
    private String instruction;

    /** Position of this step in the recipe's instructions. */
    @Column(name = "order_id", nullable = false)
    private Integer orderId;

    /** Assigns a UUID before the entity is first stored if it has none. */
    @PrePersist
    private void ensureUuid() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
    }

}
