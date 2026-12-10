package org.example.com619.com619controller.dto.request.recipe;

import java.util.UUID;

/**
 * Request to add a comment or reply to a recipe.

 * @param value text of the comment

 * @param parentCommentUuid identifier of the parent comment, or {@code null} for a top-level comment
 */
public record CreateRecipeCommentRequest(
        String value,
        UUID parentCommentUuid
) {}