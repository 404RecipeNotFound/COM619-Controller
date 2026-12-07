package org.example.com619.com619controller.dto.request.recipe;

public record UpdateRecipeCommentRequest(
        String value,
        Boolean isPinned
) {}