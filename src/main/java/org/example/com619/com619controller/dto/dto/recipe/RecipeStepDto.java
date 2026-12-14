package org.example.com619.com619controller.dto.dto.recipe;

import java.util.UUID;

/**
 * Preparation step included in a recipe response.

 * @param uuid unique identifier of the step

 * @param instruction instruction text for the step

 * @param orderId position of the step in the recipe
 */
public record RecipeStepDto(
        UUID uuid,
        String instruction,
        Integer orderId
) {
}