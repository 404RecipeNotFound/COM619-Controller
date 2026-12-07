package org.example.com619.com619controller.dto.dto.recipe;

import java.time.LocalDateTime;
import java.util.UUID;

public record RecipePhotoDto(
        UUID uuid,
        byte[] imageData,
        Integer orderId,
        LocalDateTime createdAt
) {
}