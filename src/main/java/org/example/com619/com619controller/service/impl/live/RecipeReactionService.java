package org.example.com619.com619controller.service.impl.live;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.example.com619.com619controller.dto.dto.recipe.RecipeReactionsDto;
import org.example.com619.com619controller.entity.ReactionType;
import org.example.com619.com619controller.entity.Reactions;
import org.example.com619.com619controller.entity.RecipeReactions;
import org.example.com619.com619controller.entity.Recipes;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.RecipeReactionsRepository;
import org.example.com619.com619controller.repository.RecipesRepository;
import org.example.com619.com619controller.service.RecipeReactionServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.UUID;

/**
 * Database-backed likes and favourites.
 *
 * <p>Every change locks the recipe until it finishes, so a double click cannot add the same reaction twice.
 */
@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "false", matchIfMissing = true)
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RecipeReactionService implements RecipeReactionServiceInterface {

    private final RecipesRepository recipesRepository;
    private final RecipeReactionsRepository recipeReactionsRepository;
    private final MeterRegistry meterRegistry;

    @Override
    public RecipeReactionsDto getReactions(UUID recipeUuid, UUID currentUserId) {
        Recipes recipe = recipesRepository.findByUuid(recipeUuid).orElseThrow(this::recipeNotFound);
        requireVisible(recipe, currentUserId);
        return toDto(recipe, currentUserId);
    }

    @Override
    @Transactional
    public RecipeReactionsDto addReaction(UUID recipeUuid, UUID currentUserId, ReactionType type) {
        Recipes recipe = findRecipeForUpdate(recipeUuid);
        requireVisible(recipe, currentUserId);
        if (!hasReaction(recipe, currentUserId, type)) {
            Users user = recipesRepository.findAuthorByUuid(currentUserId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
            Reactions reaction = recipeReactionsRepository.findReactionByName(type.getReactionName())
                    .orElseThrow(() -> new IllegalStateException("Missing reaction: " + type.getReactionName()));

            RecipeReactions recipeReaction = new RecipeReactions();
            recipeReaction.setRecipe(recipe);
            recipeReaction.setUser(user);
            recipeReaction.setReaction(reaction);
            recipeReactionsRepository.save(recipeReaction);
            meterRegistry.counter("recipe.reaction.added.count", "type", type.name().toLowerCase(Locale.ROOT))
                    .increment();
        }
        return toDto(recipe, currentUserId);
    }

    @Override
    @Transactional
    public void removeReaction(UUID recipeUuid, UUID currentUserId, ReactionType type) {
        Recipes recipe = findRecipeForUpdate(recipeUuid);
        boolean hadReaction = hasReaction(recipe, currentUserId, type);
        recipeReactionsRepository.deleteByRecipeAndUserUuidAndReactionName(
                recipe, currentUserId, type.getReactionName());
        if (hadReaction) {
            meterRegistry.counter("recipe.reaction.removed.count", "type", type.name().toLowerCase(Locale.ROOT))
                    .increment();
        }
    }

    private Recipes findRecipeForUpdate(UUID recipeUuid) {
        return recipesRepository.findByUuidForUpdate(recipeUuid).orElseThrow(this::recipeNotFound);
    }

    private void requireVisible(Recipes recipe, UUID currentUserId) {
        boolean isRestricted = recipe.getIsDraft() || !recipe.getIsPublic();
        if (isRestricted && !recipe.getCreatedByUser().getUuid().equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Recipe is not accessible");
        }
    }

    private ResponseStatusException recipeNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found");
    }

    private boolean hasReaction(Recipes recipe, UUID userUuid, ReactionType type) {
        return recipeReactionsRepository.existsByRecipeAndUserUuidAndReactionName(
                recipe, userUuid, type.getReactionName());
    }

    private long countReactions(Recipes recipe, ReactionType type) {
        return recipeReactionsRepository.countByRecipeAndReactionName(recipe, type.getReactionName());
    }

    private RecipeReactionsDto toDto(Recipes recipe, UUID currentUserId) {
        return new RecipeReactionsDto(
                countReactions(recipe, ReactionType.LIKE),
                countReactions(recipe, ReactionType.FAVOURITE),
                hasReaction(recipe, currentUserId, ReactionType.LIKE),
                hasReaction(recipe, currentUserId, ReactionType.FAVOURITE)
        );
    }
}
