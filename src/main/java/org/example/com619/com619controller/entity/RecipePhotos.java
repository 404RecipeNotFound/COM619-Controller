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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

/** Image and display order associated with a recipe. */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"recipe", "imageData"})
@Entity
@Table(
        name = "recipe_photos",
        schema = "recipe",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_recipe_photos_recipe_order",
                        columnNames = {"recipe_id", "order_id"}
                )
        }
)
public class RecipePhotos {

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

    /** Recipe that owns this photo. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipes recipe;

    /**
     * Raw image bytes stored for the photo. Stored as bytea, not a Postgres large object (see
     * migration 016): large objects can only be read inside a transaction and outlive their row.
     */
    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(name = "image_data", nullable = false)
    private byte[] imageData;

    /**
     * Position of this photo in the recipe's photo list.
     * MIME type of {@link #imageData}, such as {@code image/png}.
     */
    @Column(name = "image_type", nullable = false, length = 32)
    private String imageType;

    @Column(name = "order_id", nullable = false)
    private Integer orderId;

    /** Timestamp assigned by the database when the photo is created. */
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
