package org.example.com619.com619controller.dto.dto.recipe;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * One of the current user's own recipes, for their "My recipes" list. Drafts and private recipes are included.
 */
public record RecipeSummaryDto(
        UUID uuid,
        String title,
        String description,
        Boolean isPublic,
        Boolean isDraft,
        LocalDateTime createdAt
) {
}
