package org.example.com619.com619controller.dto.dto.recipe;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RecipeCommentDto(
        UUID uuid,
        UUID recipeUuid,
        UUID authorUuid,
        String authorDisplayName,
        UUID parentCommentUuid,
        String value,
        boolean isPinned,
        Instant createdAt,
        Instant lastModified,
        List<RecipeCommentDto> replies
) {}