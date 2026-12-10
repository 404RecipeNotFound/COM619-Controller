package org.example.com619.com619controller.dto.request.recipe;
/**
 * Request to create a recipe draft.

 * @param title initial title of the draft

 * @param description initial description of the draft
 */
public record CreateRecipeDraftRequest(
        String title,
        String description
) {
}