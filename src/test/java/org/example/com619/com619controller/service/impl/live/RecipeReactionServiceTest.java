package org.example.com619.com619controller.service.impl.live;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.persistence.EntityManager;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.example.com619.com619controller.dto.dto.recipe.RecipeReactionsDto;
import org.example.com619.com619controller.entity.ReactionType;
import org.example.com619.com619controller.entity.Recipes;
import org.example.com619.com619controller.entity.Users;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Runs against the real database. Every test is rolled back.
 */
@SpringBootTest
@Transactional
class RecipeReactionServiceTest {

    @Autowired
    private RecipeReactionService service;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private MeterRegistry meterRegistry;

    private Users author;
    private UUID user;
    private UUID otherUser;
    private Recipes recipe;

    @BeforeEach
    void setUp() {
        author = persistUser();
        user = persistUser().getUuid();
        otherUser = persistUser().getUuid();
        recipe = persistRecipe();
    }

    @Test
    void countsReactionsAndMarksTheCurrentUsersOwn() {
        add(user, ReactionType.LIKE);
        add(user, ReactionType.FAVOURITE);

        assertThat(add(otherUser, ReactionType.LIKE)).isEqualTo(new RecipeReactionsDto(2L, 1L, true, false));
        assertThat(get(user)).isEqualTo(new RecipeReactionsDto(2L, 1L, true, true));
        assertThat(get(author.getUuid())).isEqualTo(new RecipeReactionsDto(2L, 1L, false, false));
    }

    @Test
    void reactingTwiceCountsOnce() {
        double likesBefore = meterRegistry.counter("recipe.reaction.added.count", "type", "like").count();
        add(user, ReactionType.LIKE);

        assertThat(add(user, ReactionType.LIKE)).isEqualTo(new RecipeReactionsDto(1L, 0L, true, false));
        assertThat(meterRegistry.counter("recipe.reaction.added.count", "type", "like").count())
                .isEqualTo(likesBefore + 1);
    }

    @Test
    void removesOnlyTheUsersOwnReactionOfThatType() {
        add(user, ReactionType.LIKE);
        add(user, ReactionType.FAVOURITE);
        add(otherUser, ReactionType.LIKE);
        double removalsBefore = meterRegistry.counter("recipe.reaction.removed.count", "type", "like").count();

        remove(user, ReactionType.LIKE);
        remove(user, ReactionType.LIKE);

        assertThat(meterRegistry.counter("recipe.reaction.removed.count", "type", "like").count())
                .isEqualTo(removalsBefore + 1);
        assertThat(get(user)).isEqualTo(new RecipeReactionsDto(1L, 1L, false, true));
    }

    @Test
    void onlyAllowsRemovingOnceTheRecipeIsPrivate() {
        add(user, ReactionType.FAVOURITE);
        entityManager.find(Recipes.class, recipe.getId()).setIsPublic(false);

        assertStatus(HttpStatus.FORBIDDEN, () -> get(user));
        assertStatus(HttpStatus.FORBIDDEN, () -> add(user, ReactionType.LIKE));
        remove(user, ReactionType.FAVOURITE);

        assertThat(get(author.getUuid())).isEqualTo(new RecipeReactionsDto(0L, 0L, false, false));
    }

    @Test
    void missingRecipeIsNotFound() {
        UUID missing = UUID.randomUUID();

        assertStatus(HttpStatus.NOT_FOUND, () -> service.getReactions(missing, user));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.addReaction(missing, user, ReactionType.LIKE));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.removeReaction(missing, user, ReactionType.LIKE));
    }

    private RecipeReactionsDto get(UUID userUuid) {
        flushAndClear();
        return service.getReactions(recipe.getUuid(), userUuid);
    }

    private RecipeReactionsDto add(UUID userUuid, ReactionType type) {
        flushAndClear();
        return service.addReaction(recipe.getUuid(), userUuid, type);
    }

    private void remove(UUID userUuid, ReactionType type) {
        flushAndClear();
        service.removeReaction(recipe.getUuid(), userUuid, type);
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private Users persistUser() {
        Users newUser = new Users();
        newUser.setEmail(UUID.randomUUID() + "@example.com");
        newUser.setPassword("not-a-real-hash");
        newUser.setFirstName("Test");
        newUser.setSurname("User");
        entityManager.persist(newUser);
        return newUser;
    }

    private Recipes persistRecipe() {
        Recipes newRecipe = new Recipes();
        newRecipe.setCreatedByUser(author);
        newRecipe.setTitle("Test recipe");
        newRecipe.setIsDraft(false);
        entityManager.persist(newRecipe);
        return newRecipe;
    }

    private static void assertStatus(HttpStatus expected, ThrowingCallable call) {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(call)
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }
}
