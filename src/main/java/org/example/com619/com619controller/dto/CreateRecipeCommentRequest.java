package org.example.com619.com619controller.dto;

import java.util.UUID;

public record CreateRecipeCommentRequest(
        String value,
        UUID parentCommentUuid
) {}