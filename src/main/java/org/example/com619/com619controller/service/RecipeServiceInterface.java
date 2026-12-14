package org.example.com619.com619controller.service;

import org.example.com619.com619controller.dto.dto.recipe.RecipeDetailDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeSummaryDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeDraftRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/** Defines operations for retrieving and managing recipes. */
public interface RecipeServiceInterface {

    /**
     * Returns a recipe. Drafts and private recipes are only visible to their author.
     * @param recipeUuid unique identifier of the recipe
     * @param currentUserId unique identifier of the requesting user, or {@code null} for a guest
     * @return the requested recipe details
     */
    RecipeDetailDto getRecipeByUuid(UUID recipeUuid, UUID currentUserId);

    /**
     * Returns a page of the current user's own recipes, newest first, drafts and private recipes included.
     */
    Page<RecipeSummaryDto> getOwnRecipes(UUID currentUserId, Pageable pageable);

    /**
     * Creates a private draft owned by the current user.
     *
     * @param request optional initial title and description, may be {@code null}
     * @param currentUserId unique identifier of the recipe author
     * @return the newly created draft
     */
    RecipeDetailDto createRecipeDraft(UUID currentUserId, CreateRecipeDraftRequest request);

    /**
     * Replaces the recipe's fields, steps and ingredients with the submitted editor state.
     * Photos are not changed. Only the author may update a recipe.
     * @param recipeUuid unique identifier of the recipe
     * @param currentUserId unique identifier of the requesting user
     * @param request new recipe and child-entry values
     * @return updated recipe details
     */
    RecipeDetailDto updateRecipe(UUID recipeUuid, UUID currentUserId, UpdateRecipeRequest request);

    /**
     * Deletes a recipe and everything attached to it. Only the author may delete a recipe.
     * @param recipeUuid unique identifier of the recipe
     * @param currentUserId unique identifier of the requesting user
     */
    void deleteRecipe(UUID recipeUuid, UUID currentUserId);
}
