package org.example.com619.com619controller.dto;

import java.util.UUID;

public record RecipeStepDto(
        UUID uuid,
        String instruction,
        Integer orderId
) {
}