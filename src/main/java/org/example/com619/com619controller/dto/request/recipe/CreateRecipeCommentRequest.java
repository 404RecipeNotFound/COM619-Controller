package org.example.com619.com619controller.dto.request.recipe;

import java.util.UUID;

public record CreateRecipeCommentRequest(
        String value,
        UUID parentCommentUuid
) {}