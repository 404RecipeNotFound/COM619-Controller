package org.example.com619.com619controller.dto.dto.recipe;

import java.util.UUID;

/**
 * Ingredient entry included in a recipe response.

 * @param uuid unique identifier of this recipe ingredient entry

 * @param ingredientUuid unique identifier of the catalog ingredient

 * @param ingredientName display name of the catalog ingredient

 * @param measurement amount or measurement for the ingredient

 * @param description optional ingredient-specific notes
 */
public record RecipeIngredientDto(
        UUID uuid,
        UUID ingredientUuid,
        String ingredientName,
        String measurement,
        String description
) {
}