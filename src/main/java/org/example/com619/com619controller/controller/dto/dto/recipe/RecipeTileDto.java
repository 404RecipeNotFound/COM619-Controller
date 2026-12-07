package org.example.com619.com619controller.controller.dto.dto.recipe;

import java.util.UUID;

public record RecipeTileDto(
        UUID uuid,
        String title,
        String description,
        UUID authorUuid,
        byte[] photo,
        Long likesCount,
        Long favouritesCount
) {
}
