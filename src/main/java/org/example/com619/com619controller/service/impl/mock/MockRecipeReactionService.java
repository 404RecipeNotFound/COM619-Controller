package org.example.com619.com619controller.service.impl.mock;

import org.example.com619.com619controller.dto.dto.recipe.RecipeReactionsDto;
import org.example.com619.com619controller.entity.ReactionType;
import org.example.com619.com619controller.service.RecipeReactionServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory likes and favourites for local development and tests, on the recipes in {@link MockRecipeService}.
 */
@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true")
public class MockRecipeReactionService implements RecipeReactionServiceInterface {

    private record ReactionRecord(UUID recipeUuid, UUID userUuid, ReactionType type) {
    }

    private final Set<ReactionRecord> reactions = ConcurrentHashMap.newKeySet();
    private final MockRecipeService recipeService;

    public MockRecipeReactionService(MockRecipeService recipeService) {
        this.recipeService = recipeService;
        seedTestData();
    }

    private void seedTestData() {
        UUID recipeUuid = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID userUuid = UUID.fromString("33333333-3333-3333-3333-333333333333");
        reactions.add(new ReactionRecord(recipeUuid, userUuid, ReactionType.LIKE));
        reactions.add(new ReactionRecord(recipeUuid, userUuid, ReactionType.FAVOURITE));
    }

    @Override
    public RecipeReactionsDto getReactions(UUID recipeUuid, UUID currentUserId) {
        requireVisible(recipeUuid, currentUserId);
        return toDto(recipeUuid, currentUserId);
    }

    @Override
    public RecipeReactionsDto addReaction(UUID recipeUuid, UUID currentUserId, ReactionType type) {
        requireVisible(recipeUuid, currentUserId);
        reactions.add(new ReactionRecord(recipeUuid, currentUserId, type));
        return toDto(recipeUuid, currentUserId);
    }

    @Override
    public void removeReaction(UUID recipeUuid, UUID currentUserId, ReactionType type) {
        // Throws 404 if the recipe does not exist.
        recipeService.getAuthorUuid(recipeUuid);
        reactions.remove(new ReactionRecord(recipeUuid, currentUserId, type));
    }

    private void requireVisible(UUID recipeUuid, UUID currentUserId) {
        // Throws 404 or 403 if the user cannot see the recipe.
        recipeService.getRecipeByUuid(recipeUuid, currentUserId);
    }

    private RecipeReactionsDto toDto(UUID recipeUuid, UUID currentUserId) {
        return new RecipeReactionsDto(
                countReactions(recipeUuid, ReactionType.LIKE),
                countReactions(recipeUuid, ReactionType.FAVOURITE),
                reactions.contains(new ReactionRecord(recipeUuid, currentUserId, ReactionType.LIKE)),
                reactions.contains(new ReactionRecord(recipeUuid, currentUserId, ReactionType.FAVOURITE))
        );
    }

    private long countReactions(UUID recipeUuid, ReactionType type) {
        return reactions.stream()
                .filter(reaction -> reaction.recipeUuid().equals(recipeUuid) && reaction.type() == type)
                .count();
    }
}
