package org.example.com619.com619controller.dto.request.recipe;
/**
 * Request to edit a comment and optionally change its pinned state.

 * @param value replacement comment text

 * @param isPinned new pinned state, or {@code null} when unchanged
 */
public record UpdateRecipeCommentRequest(
        String value,
        Boolean isPinned
) {}