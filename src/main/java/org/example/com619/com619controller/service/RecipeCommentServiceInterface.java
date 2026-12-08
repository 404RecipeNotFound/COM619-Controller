package org.example.com619.com619controller.service;

import org.example.com619.com619controller.dto.dto.recipe.RecipeCommentDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeCommentRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeCommentRequest;

import java.util.List;
import java.util.UUID;

public interface RecipeCommentServiceInterface {

    /**
     * Returns top-level comments with their replies. Pinned comments come first, then the newest.
     * Replies are oldest first.
     */
    List<RecipeCommentDto> getCommentsForRecipe(UUID recipeUuid, UUID currentUserId);

    /**
     * Adds a comment, or a reply if the request has a parent comment.
     */
    RecipeCommentDto addComment(UUID recipeUuid, UUID currentUserId, CreateRecipeCommentRequest request);

    /**
     * Changes the text (comment author only), pins or unpins (recipe author only), or both.
     * If either change is not allowed, nothing is changed.
     */
    RecipeCommentDto updateComment(
            UUID recipeUuid, UUID commentUuid, UUID currentUserId, UpdateRecipeCommentRequest request);

    /**
     * Deletes a comment and its replies. Allowed for the comment author and the recipe author.
     */
    void deleteComment(UUID recipeUuid, UUID commentUuid, UUID currentUserId);
}
