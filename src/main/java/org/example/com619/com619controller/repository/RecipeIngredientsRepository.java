package org.example.com619.com619controller.repository;

import org.example.com619.com619controller.entity.Ingredients;
import org.example.com619.com619controller.entity.RecipeIngredients;
import org.example.com619.com619controller.entity.Recipes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface RecipeIngredientsRepository extends JpaRepository<RecipeIngredients, Long> {

    @Query("select i from RecipeIngredients i join fetch i.ingredient where i.recipe = :recipe order by i.id")
    List<RecipeIngredients> findByRecipe(Recipes recipe);

    @Query("select i.uuid from RecipeIngredients i where i.recipe = :recipe")
    Set<UUID> findUuidsByRecipe(Recipes recipe);

    @Modifying
    @Query("delete from RecipeIngredients i where i.recipe = :recipe")
    void deleteAllForRecipe(Recipes recipe);

    /**
     * Inserts a row with a chosen UUID, so a row keeps its UUID when it is replaced.
     */
    @Modifying
    @Query("""
            insert into RecipeIngredients (uuid, recipe, ingredient, measurement, description)
            values (:uuid, :recipe, :ingredient, :measurement, :description)
            """)
    void insert(UUID uuid, Recipes recipe, Ingredients ingredient, String measurement, String description);
}
