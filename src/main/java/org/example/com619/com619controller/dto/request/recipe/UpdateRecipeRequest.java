package org.example.com619.com619controller.dto.request.recipe;

import java.util.List;
import java.util.UUID;

/**
 * Request containing recipe fields and child entries to create or update.
 * @param title recipe title
 * @param description recipe description
 * @param timeToCook cooking time in minutes
 * @param preparationTime preparation time in minutes
 * @param portion number of portions
 * @param isPublic whether the recipe is publicly visible
 * @param isDraft whether the recipe remains a draft
 * @param steps steps to create or update
 * @param ingredients ingredients to create or update
 */
public record UpdateRecipeRequest(
        String title,
        String description,
        Float timeToCook,
        Float preparationTime,
        Long portion,
        Boolean isPublic,
        Boolean isDraft,
        List<UpsertRecipeStepRequest> steps,
        List<UpsertRecipeIngredientRequest> ingredients
) {
    /**
     * Step data used to create or update a recipe step.
     * @param uuid existing step identifier, or {@code null} to create a step
     * @param instruction instruction text for the step
     * @param orderId position of the step in the recipe
     */
    public record UpsertRecipeStepRequest(
            UUID uuid,
            String instruction,
            Integer orderId
    ) {
    }

    /**
     * Ingredient data used to create or update a recipe ingredient.
     * @param uuid existing recipe ingredient identifier, or {@code null} to create an entry
     * @param ingredientUuid catalog ingredient identifier
     * @param measurement amount or measurement for the ingredient
     * @param description optional ingredient-specific notes
     */
    public record UpsertRecipeIngredientRequest(
            UUID uuid,
            UUID ingredientUuid,
            String measurement,
            String description
    ) {
    }
}