package org.example.com619.com619controller.dto.request.recipe;

import java.util.List;
import java.util.UUID;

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
     * When {@code uuid} is {@code null}, the service creates a new {@code RecipeSteps} row;
     * when present, it updates the existing step on this recipe.
     */
    public record UpsertRecipeStepRequest(
            UUID uuid,
            String instruction,
            Integer orderId
    ) {
    }

    /**
     * When {@code uuid} is {@code null}, the service creates a new {@code RecipeIngredients} row;
     * when present, it updates the existing ingredient row on this recipe.
     */
    public record UpsertRecipeIngredientRequest(
            UUID uuid,
            UUID ingredientUuid,
            String measurement,
            String description
    ) {
    }
}