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
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.UUID;

/** Recipe record containing its author, details, and visibility state. */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "createdByUser")
@Entity
@Table(name = "recipes", schema = "recipe")
public class Recipes {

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

    /** User who created the recipe. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private Users createdByUser;

    /** Recipe title. */
    @Column(name = "title", columnDefinition = "TEXT", nullable = false)
    private String title;

    /** Optional recipe description. */
    @Column(name = "description", columnDefinition = "TEXT", nullable = true)
    private String description;

    /** Optional cooking time in minutes. */
    @Column(name = "time_to_cook", nullable = true)
    private Float timeToCook;

    /** Optional preparation time in minutes. */
    @Column(name = "preparation_time", nullable = true)
    private Float preparationTime;

    /** Optional number of portions produced. */
    @Column(name = "yield", nullable = true)
    private Long portion;

    /** Whether the recipe is visible to the public. */
    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = true;

    /** Whether the recipe is currently a draft. */
    @Column(name = "is_draft", nullable = false)
    private Boolean isDraft = false;

    /** Timestamp assigned by the database when the recipe is created. */
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Assigns a UUID before the entity is first stored if it has none. */
    @PrePersist
    private void ensureUuid() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
    }
}
