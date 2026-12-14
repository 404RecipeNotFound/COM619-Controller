package org.example.com619.com619controller.service;

import org.example.com619.com619controller.dto.dto.recipe.RecipeCommentDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeCommentRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeCommentRequest;

import java.util.List;
import java.util.UUID;

/** Defines operations for reading and managing recipe comments and replies. */
public interface RecipeCommentServiceInterface {

    /**
     * Returns top-level comments with their replies. Pinned comments come first, then the newest.
     * Replies are oldest first.
     * @param recipeUuid unique identifier of the recipe
     * @param currentUserId unique identifier of the requesting user, or {@code null} for a guest
     * @return top-level comments with their replies
     */
    List<RecipeCommentDto> getCommentsForRecipe(UUID recipeUuid, UUID currentUserId);

    /**
     * Adds a comment, or a reply if the request has a parent comment.
     * @param recipeUuid unique identifier of the recipe
     * @param currentUserId unique identifier of the comment author
     * @param request comment text and optional parent comment identifier
     * @return the created comment
     */
    RecipeCommentDto addComment(UUID recipeUuid, UUID currentUserId, CreateRecipeCommentRequest request);

    /**
     * Changes the text (comment author only), pins or unpins (recipe author only), or both.
     * If either change is not allowed, nothing is changed.
     * @param recipeUuid unique identifier of the recipe
     * @param commentUuid unique identifier of the comment
     * @param currentUserId unique identifier of the requesting user
     * @param request updated text and/or pinned state
     * @return the updated comment
     */
    RecipeCommentDto updateComment(
            UUID recipeUuid, UUID commentUuid, UUID currentUserId, UpdateRecipeCommentRequest request);

    /**
     * Deletes a comment and its replies. Allowed for the comment author and the recipe author.
     * @param recipeUuid unique identifier of the recipe
     * @param commentUuid unique identifier of the comment
     * @param currentUserId unique identifier of the requesting user
     */
    void deleteComment(UUID recipeUuid, UUID commentUuid, UUID currentUserId);
}
