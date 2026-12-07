package org.example.com619.com619controller.dto.dto.recipe;

import java.util.UUID;

public record RecipeIngredientDto(
        UUID uuid,
        UUID ingredientUuid,
        String ingredientName,
        String measurement,
        String description
) {
}