package org.example.com619.com619controller.service.impl.mock;

import org.example.com619.com619controller.dto.dto.stats.UserStatsDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeCommentRequest;
import org.junit.jupiter.api.Test;

import java.time.ZoneId;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MockUserStatsServiceTest {

    private static final UUID AUTHOR = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID RECIPE = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final ZoneId ZONE = ZoneId.of("Europe/London");

    private final MockRecipeService recipeService = new MockRecipeService();
    private final MockRecipeCommentService commentService = new MockRecipeCommentService(recipeService);
    private final MockUserStatsService service = new MockUserStatsService(recipeService, commentService);

    @Test
    void returnsSampleStatsWithoutTheDraft() {
        UserStatsDto stats = service.getUserStats(AUTHOR, 15, ZONE);

        assertThat(stats.sharedRecipes()).isEqualTo(1);
        assertThat(stats.recipes()).singleElement().satisfies(recipe -> {
            assertThat(recipe.recipeUuid()).isEqualTo(RECIPE);
            assertThat(recipe.title()).isEqualTo("Spiced Shortbread");
        });
        assertThat(stats.totalLikes()).isEqualTo(14);
        assertThat(stats.totalFavourites()).isEqualTo(5);
        assertThat(stats.dailyLikes()).hasSize(15);
        assertThat(stats.dailyLikes().get(14).likes()).isEqualTo(1);
        assertThat(stats.likesPreviousPeriod()).isEqualTo(4);
    }

    @Test
    void countsNewCommentsAndReplies() {
        assertThat(service.getUserStats(AUTHOR, 15, ZONE).totalComments()).isEqualTo(2);

        commentService.addComment(RECIPE, AUTHOR, new CreateRecipeCommentRequest("Thanks", null));

        assertThat(service.getUserStats(AUTHOR, 15, ZONE).totalComments()).isEqualTo(3);
    }

    @Test
    void userWithoutRecipesGetsZeros() {
        UserStatsDto stats = service.getUserStats(UUID.randomUUID(), 7, ZONE);

        assertThat(stats.sharedRecipes()).isZero();
        assertThat(stats.recipes()).isEmpty();
        assertThat(stats.dailyLikes()).hasSize(7).allSatisfy(day -> assertThat(day.likes()).isZero());
    }
}
