package org.example.com619.com619controller.service.impl.mock;

import org.example.com619.com619controller.dto.dto.recipe.RecipeDetailDto;
import org.example.com619.com619controller.dto.dto.stats.RecipeStatsDto;
import org.example.com619.com619controller.dto.dto.stats.UserStatsDto;
import org.example.com619.com619controller.policy.UserStatsPolicy;
import org.example.com619.com619controller.service.UserStatsServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Stats for local development and tests, on the recipes in {@link MockRecipeService} and the comments in
 * {@link MockRecipeCommentService}. Likes and favourites are sample data because nothing can add them yet.
 */
@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true")
public class MockUserStatsService implements UserStatsServiceInterface {

    private static final UUID SAMPLE_RECIPE_UUID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    // How many days ago each like was made, so there are always recent ones to show.
    private static final Map<UUID, List<Integer>> LIKES_DAYS_AGO = Map.of(
            SAMPLE_RECIPE_UUID, List.of(0, 1, 1, 2, 4, 4, 4, 9, 13, 16, 20, 20, 27, 45)
    );
    private static final Map<UUID, Long> FAVOURITES = Map.of(SAMPLE_RECIPE_UUID, 5L);

    private final MockRecipeService recipeService;
    private final MockRecipeCommentService commentService;

    public MockUserStatsService(MockRecipeService recipeService, MockRecipeCommentService commentService) {
        this.recipeService = recipeService;
        this.commentService = commentService;
    }

    @Override
    public UserStatsDto getUserStats(UUID currentUserId, int days, ZoneId timeZone) {
        UserStatsPolicy.validateDays(days);
        LocalDate today = LocalDate.now(timeZone);
        List<RecipeStatsDto> recipes = recipeService.getSharedRecipes(currentUserId).stream()
                .map(this::toRecipeStats)
                .toList();
        List<LocalDate> likeDates = recipes.stream()
                .flatMap(recipe -> likesDaysAgo(recipe.recipeUuid()).stream())
                .map(today::minusDays)
                .toList();
        return UserStatsPolicy.toStats(recipes, likeDates, today, days);
    }

    private RecipeStatsDto toRecipeStats(RecipeDetailDto recipe) {
        return new RecipeStatsDto(
                recipe.uuid(),
                recipe.title(),
                (long) likesDaysAgo(recipe.uuid()).size(),
                FAVOURITES.getOrDefault(recipe.uuid(), 0L),
                commentService.countComments(recipe.uuid())
        );
    }

    private List<Integer> likesDaysAgo(UUID recipeUuid) {
        return LIKES_DAYS_AGO.getOrDefault(recipeUuid, List.of());
    }
}
