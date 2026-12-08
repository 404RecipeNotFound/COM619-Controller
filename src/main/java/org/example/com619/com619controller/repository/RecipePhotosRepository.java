package org.example.com619.com619controller.repository;

import org.example.com619.com619controller.entity.RecipePhotos;
import org.example.com619.com619controller.entity.Recipes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface RecipePhotosRepository extends JpaRepository<RecipePhotos, Long> {

    List<RecipePhotos> findByRecipeOrderByOrderId(Recipes recipe);

    long countByRecipe(Recipes recipe);

    /**
     * Returns the position of the recipe's last photo, or 0 if it has none.
     */
    @Query("select coalesce(max(p.orderId), 0) from RecipePhotos p where p.recipe = :recipe")
    int findLastOrderId(Recipes recipe);

    // Postgres stores the images as large objects, outside the recipe_photos table. Deleting a row
    // does not delete its image, so call one of these first or the image stays in the database forever.

    @Query(value = """
            select lo_unlink(image_data) from recipe.recipe_photos
            where recipe_id = :recipeId and uuid = :photoUuid
            """, nativeQuery = true)
    List<Integer> deleteImage(Long recipeId, UUID photoUuid);

    @Query(value = "select lo_unlink(image_data) from recipe.recipe_photos where recipe_id = :recipeId",
            nativeQuery = true)
    List<Integer> deleteAllImages(Long recipeId);

    /**
     * Returns the number of photos deleted, which is 0 if the photo is not on this recipe.
     */
    @Modifying
    @Query("delete from RecipePhotos p where p.recipe = :recipe and p.uuid = :photoUuid")
    int deletePhoto(Recipes recipe, UUID photoUuid);

    @Modifying
    @Query("delete from RecipePhotos p where p.recipe = :recipe")
    void deleteAllForRecipe(Recipes recipe);
}
