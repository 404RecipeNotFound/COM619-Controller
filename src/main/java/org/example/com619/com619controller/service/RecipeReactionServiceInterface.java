package org.example.com619.com619controller.service;

import org.example.com619.com619controller.dto.dto.recipe.RecipeReactionsDto;
import org.example.com619.com619controller.entity.ReactionType;

import java.util.UUID;

public interface RecipeReactionServiceInterface {

    /**
     * Gets a recipe's like and favourite counts, and which of them the user has added.
     * Drafts and private recipes are only available to their author.
     */
    RecipeReactionsDto getReactions(UUID recipeUuid, UUID currentUserId);

    /**
     * Adds the user's like or favourite. Does nothing if they already have it.
     * Drafts and private recipes are only available to their author.
     *
     * @return the recipe's reactions after the change
     */
    RecipeReactionsDto addReaction(UUID recipeUuid, UUID currentUserId, ReactionType type);

    /**
     * Removes the user's like or favourite. Does nothing if they don't have it.
     * This still works after a recipe is made private, so users can always clear their own reactions.
     */
    void removeReaction(UUID recipeUuid, UUID currentUserId, ReactionType type);
}
