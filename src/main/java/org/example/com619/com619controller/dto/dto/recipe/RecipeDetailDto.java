package org.example.com619.com619controller.dto.dto.recipe;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record RecipeDetailDto(
        UUID uuid,
        UUID authorUuid,
        String title,
        String description,
        Float timeToCook,
        Float preparationTime,
        Long portion,
        Boolean isPublic,
        Boolean isDraft,
        LocalDateTime createdAt,
        List<RecipeIngredientDto> ingredients,
        List<RecipePhotoDto> photos,
        List<RecipeStepDto> steps
) {
}