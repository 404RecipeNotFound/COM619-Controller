package org.example.com619.com619controller.service;

import org.example.com619.com619controller.dto.CreateRecipeCommentRequest;
import org.example.com619.com619controller.dto.RecipeCommentDto;
import org.example.com619.com619controller.dto.UpdateRecipeCommentRequest;

import java.util.List;
import java.util.UUID;

public interface RecipeCommentServiceInterface {
    List<RecipeCommentDto> getCommentsForRecipe(UUID recipeUuid, UUID currentUserId);
    RecipeCommentDto addComment(UUID recipeUuid, UUID currentUserId, CreateRecipeCommentRequest request);
    RecipeCommentDto updateComment(UUID recipeUuid, UUID commentUuid, UUID currentUserId, UpdateRecipeCommentRequest request);
    RecipeCommentDto setCommentPinned(UUID recipeUuid, UUID commentUuid, UUID currentUserId, boolean pinned);
    void deleteComment(UUID recipeUuid, UUID commentUuid, UUID currentUserId);
}