package org.example.com619.com619controller.dto.dto.recipe;

import java.util.UUID;

public record RecipeStepDto(
        UUID uuid,
        String instruction,
        Integer orderId
) {
}