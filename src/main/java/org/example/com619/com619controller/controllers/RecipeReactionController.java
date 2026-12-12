package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.dto.dto.recipe.RecipeReactionsDto;
import org.example.com619.com619controller.entity.ReactionType;
import org.example.com619.com619controller.service.RecipeReactionServiceInterface;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

// The current user is read with expression = "uuid" because Users.id is the internal Long id.
@RestController
@RequestMapping("/recipe/{recipeUuid}/reactions")
@PreAuthorize("isAuthenticated()")
public class RecipeReactionController {

    private final RecipeReactionServiceInterface recipeReactionService;

    public RecipeReactionController(RecipeReactionServiceInterface recipeReactionService) {
        this.recipeReactionService = recipeReactionService;
    }

    /**
     * Returns a recipe's like and favourite counts, and whether the current user has added them.
     */
    @GetMapping
    public RecipeReactionsDto getReactions(
            @PathVariable UUID recipeUuid,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        return recipeReactionService.getReactions(recipeUuid, currentUserId);
    }

    /**
     * Likes a recipe. Liking it again changes nothing.
     *
     * @return the recipe's reactions after the change
     */
    @PutMapping("/like")
    public RecipeReactionsDto addLike(
            @PathVariable UUID recipeUuid,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        return recipeReactionService.addReaction(recipeUuid, currentUserId, ReactionType.LIKE);
    }

    /**
     * Removes the current user's like, if they have one.
     */
    @DeleteMapping("/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeLike(
            @PathVariable UUID recipeUuid,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        recipeReactionService.removeReaction(recipeUuid, currentUserId, ReactionType.LIKE);
    }

    /**
     * Adds a recipe to the current user's favourites. Adding it again changes nothing.
     *
     * @return the recipe's reactions after the change
     */
    @PutMapping("/favourite")
    public RecipeReactionsDto addFavourite(
            @PathVariable UUID recipeUuid,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        return recipeReactionService.addReaction(recipeUuid, currentUserId, ReactionType.FAVOURITE);
    }

    /**
     * Removes a recipe from the current user's favourites, if it is one.
     */
    @DeleteMapping("/favourite")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavourite(
            @PathVariable UUID recipeUuid,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        recipeReactionService.removeReaction(recipeUuid, currentUserId, ReactionType.FAVOURITE);
    }

    private void requireAuthenticated(UUID currentUserId) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}
