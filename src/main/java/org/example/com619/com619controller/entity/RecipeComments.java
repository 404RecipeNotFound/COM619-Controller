package org.example.com619.com619controller.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** Comment or reply posted on a recipe. */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
@ToString(exclude = {"recipe", "createdByUser", "parentComment"})
@Entity
@Table(name = "recipe_comments", schema = "recipe")
public class RecipeComments extends UuidEntity {

    /** Database-generated primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "id", nullable = false)
    private Long id;

    /** Recipe that this comment belongs to. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipes recipe;

    /** User who created the comment. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private Users createdByUser;

    /** Parent comment when this entry is a reply; null for a top-level comment. */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "parent_comment_id", nullable = true)
    private RecipeComments parentComment;

    /** Comment text. */
    @Column(name = "value", columnDefinition = "TEXT", nullable = false)
    private String value;

    /** Whether the comment is pinned on its recipe. */
    @Column(name = "is_pinned", nullable = false)
    private Boolean isPinned = false;

    /** Timestamp assigned by the database when the comment is created. */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Timestamp maintained by the database when the comment is modified. */
    @Column(name = "last_modified", nullable = false, insertable = false)
    private LocalDateTime lastModified;

}