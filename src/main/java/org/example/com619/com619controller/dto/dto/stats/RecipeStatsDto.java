package org.example.com619.com619controller.dto.dto.stats;

import java.util.UUID;

public record RecipeStatsDto(
        UUID recipeUuid,
        String title,
        Long likes,
        Long favourites,
        Long comments
) {
}
