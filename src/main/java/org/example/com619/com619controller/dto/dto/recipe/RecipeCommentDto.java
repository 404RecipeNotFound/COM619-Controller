package org.example.com619.com619controller.dto.dto.recipe;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Comment and nested replies displayed for a recipe.

 * @param uuid unique identifier of the comment

 * @param recipeUuid unique identifier of the recipe containing the comment

 * @param authorUuid unique identifier of the comment author

 * @param authorDisplayName display name shown for the author

 * @param parentCommentUuid identifier of the parent comment, or {@code null} for a top-level comment

 * @param value comment text

 * @param isPinned whether the comment is pinned

 * @param createdAt time the comment was created

 * @param lastModified time the comment was last modified

 * @param replies replies to this comment
 */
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