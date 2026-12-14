package org.example.com619.com619controller.service.impl.mock;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.example.com619.com619controller.dto.dto.recipe.RecipeReactionsDto;
import org.example.com619.com619controller.entity.ReactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class MockRecipeReactionServiceTest {

    private static final UUID RECIPE = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID DRAFT = UUID.fromString("66666666-6666-6666-6666-666666666666");
    private static final UUID AUTHOR = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID USER = UUID.randomUUID();

    private final MockRecipeReactionService service = new MockRecipeReactionService(new MockRecipeService());

    @Test
    void repeatedChangesOnlyCountOnce() {
        service.addReaction(RECIPE, USER, ReactionType.LIKE);
        service.addReaction(RECIPE, USER, ReactionType.LIKE);
        service.addReaction(RECIPE, USER, ReactionType.FAVOURITE);
        assertThat(service.getReactions(RECIPE, USER)).isEqualTo(new RecipeReactionsDto(2L, 2L, true, true));

        service.removeReaction(RECIPE, USER, ReactionType.LIKE);
        service.removeReaction(RECIPE, USER, ReactionType.LIKE);
        assertThat(service.getReactions(RECIPE, USER)).isEqualTo(new RecipeReactionsDto(1L, 2L, false, true));
    }

    @ParameterizedTest
    @EnumSource(ReactionType.class)
    void checksRecipe(ReactionType type) {
        UUID missing = UUID.randomUUID();

        assertStatus(HttpStatus.FORBIDDEN, () -> service.getReactions(DRAFT, USER));
        assertStatus(HttpStatus.FORBIDDEN, () -> service.addReaction(DRAFT, USER, type));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.getReactions(missing, USER));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.addReaction(missing, USER, type));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.removeReaction(missing, USER, type));
        assertThat(service.getReactions(DRAFT, AUTHOR)).isEqualTo(new RecipeReactionsDto(0L, 0L, false, false));
    }

    private static void assertStatus(HttpStatus expected, ThrowingCallable call) {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(call)
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }
}
