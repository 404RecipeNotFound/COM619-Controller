package org.example.com619.com619controller.dto.dto.recipe;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Detailed recipe data returned to a client.

 * @param uuid unique identifier of the recipe

 * @param authorUuid unique identifier of the recipe author

 * @param title recipe title

 * @param description recipe description

 * @param timeToCook cooking time in minutes, when provided

 * @param preparationTime preparation time in minutes, when provided

 * @param portion number of portions, when provided

 * @param isPublic whether the recipe is publicly visible

 * @param isDraft whether the recipe is a draft

 * @param createdAt time the recipe was created

 * @param ingredients ingredients associated with the recipe

 * @param photos photos associated with the recipe

 * @param steps ordered preparation steps
 */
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