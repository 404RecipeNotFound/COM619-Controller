package org.example.com619.com619controller.repository;

import org.example.com619.com619controller.entity.Recipes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface RecipeTileRepository extends JpaRepository<Recipes, Long> {

    /** Pages public, non-draft recipe metadata with the matching total for pagination. */
    @Query(
            value = """
                    SELECT recipe.uuid AS uuid,
                           recipe.title AS title,
                           recipe.description AS description,
                           author.uuid AS authorUuid
                    FROM Recipes recipe
                    JOIN recipe.createdByUser author
                    WHERE recipe.isPublic = TRUE
                      AND recipe.isDraft = FALSE
                    ORDER BY recipe.createdAt DESC, recipe.id DESC
                    """,
            countQuery = """
                    SELECT COUNT(recipe)
                    FROM Recipes recipe
                    WHERE recipe.isPublic = TRUE
                      AND recipe.isDraft = FALSE
                    """
    )
    Page<RecipeTileProjection> findVisibleRecipes(Pageable pageable);

    /**
     * Selects just the earliest photo per recipe, using photo ID to break order ties.
     */
    @Query("""
            SELECT photo.recipe.uuid AS recipeUuid,
                   photo.imageData AS photoBytes,
                   photo.imageType AS photoType
            FROM RecipePhotos photo
            WHERE photo.recipe.uuid IN :recipeUuids
              AND NOT EXISTS (
                  SELECT earlierPhoto.id
                  FROM RecipePhotos earlierPhoto
                  WHERE earlierPhoto.recipe = photo.recipe
                    AND (
                        earlierPhoto.orderId < photo.orderId
                        OR (
                            earlierPhoto.orderId = photo.orderId
                            AND earlierPhoto.id < photo.id
                        )
                    )
              )
            """)
    List<RecipePhotoProjection> findFirstPhotos(
            @Param("recipeUuids") Collection<UUID> recipeUuids
    );

    /** Aggregates Like and Favourite reaction rows separately for each recipe. */
    @Query("""
            SELECT recipeReaction.recipe.uuid AS recipeUuid,
                   LOWER(recipeReaction.reaction.name) AS reactionName,
                   COUNT(recipeReaction.id) AS reactionCount
            FROM RecipeReactions recipeReaction
            WHERE recipeReaction.recipe.uuid IN :recipeUuids
              AND LOWER(recipeReaction.reaction.name) IN ('like', 'favourite')
            GROUP BY recipeReaction.recipe.uuid, LOWER(recipeReaction.reaction.name)
            """)
    List<ReactionCountProjection> findReactionCounts(
            @Param("recipeUuids") Collection<UUID> recipeUuids
    );

    interface RecipeTileProjection {
        UUID getUuid();

        String getTitle();

        String getDescription();

        UUID getAuthorUuid();
    }

    interface RecipePhotoProjection {
        UUID getRecipeUuid();

        byte[] getPhotoBytes();

        String getPhotoType();
    }

    interface ReactionCountProjection {
        UUID getRecipeUuid();

        String getReactionName();

        Long getReactionCount();
    }
}
