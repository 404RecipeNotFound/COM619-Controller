package org.example.com619.com619controller.repository;

import org.example.com619.com619controller.entity.RecipeSteps;
import org.example.com619.com619controller.entity.Recipes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface RecipeStepsRepository extends JpaRepository<RecipeSteps, Long> {

    List<RecipeSteps> findByRecipeOrderByOrderId(Recipes recipe);

    @Query("select s.uuid from RecipeSteps s where s.recipe = :recipe")
    Set<UUID> findUuidsByRecipe(Recipes recipe);

    @Modifying
    @Query("delete from RecipeSteps s where s.recipe = :recipe")
    void deleteAllForRecipe(Recipes recipe);

    /**
     * Inserts a step with a chosen UUID, so a step keeps its UUID when it is replaced.
     */
    @Modifying
    @Query("""
            insert into RecipeSteps (uuid, recipe, instruction, orderId)
            values (:uuid, :recipe, :instruction, :orderId)
            """)
    void insert(UUID uuid, Recipes recipe, String instruction, Integer orderId);
}
