package org.example.com619.com619controller.dto;

import java.util.UUID;

public record RecipeTileDto(
        UUID recipeGuid,
        String title,
        String description,
        byte[] image,
        UUID authorGuid,
        long likesCount,
        long commentsCount,
        long favouritesCount
) {
}