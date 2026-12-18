package org.example.com619.com619controller.service.impl.live;

import jakarta.persistence.EntityManager;
import org.example.com619.com619controller.dto.dto.user.UserProfileDto;
import org.example.com619.com619controller.dto.request.user.UpdateUserProfileRequest;
import org.example.com619.com619controller.entity.Ingredients;
import org.example.com619.com619controller.entity.Reactions;
import org.example.com619.com619controller.entity.RecipeComments;
import org.example.com619.com619controller.entity.RecipeIngredients;
import org.example.com619.com619controller.entity.RecipePhotos;
import org.example.com619.com619controller.entity.RecipeReactions;
import org.example.com619.com619controller.entity.RecipeSteps;
import org.example.com619.com619controller.entity.Recipes;
import org.example.com619.com619controller.entity.Users;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.example.com619.com619controller.policy.RecipePhotoPolicy.PNG_TYPE;

/**
 * Runs profile updates and account deletion against a real Postgres database in a container. The
 * database has no cascade rules, so deleting an account depends on UsersRepository's delete queries
 * running in the right order; only a real database checks the foreign keys. Every test is rolled back.
 */
@SpringBootTest
@Testcontainers
@Transactional
class UserProfileServiceIntegrationTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserProfileService service;
    @Autowired
    private EntityManager entityManager;

    @Test
    void updateProfileTrimsAndSavesTheNames() {
        Users user = persistUser("Before", "Update");
        flushAndClear();

        UserProfileDto result = service.updateProfile(
                profileOf(user, "stale@example.com"),
                new UpdateUserProfileRequest("  Zoë Li  ", "  O'Connor "));
        flushAndClear();

        Users saved = findUser(user.getUuid());
        assertThat(saved.getFirstName()).isEqualTo("Zoë Li");
        assertThat(saved.getSurname()).isEqualTo("O'Connor");
        // The email comes from the database, not from the caller's possibly stale copy.
        assertThat(result.email()).isEqualTo(user.getEmail());
        assertThat(result.firstName()).isEqualTo("Zoë Li");
        assertThat(result.surname()).isEqualTo("O'Connor");
    }

    @Test
    void updateProfileRejectsAnInvalidNameAndKeepsTheOldOne() {
        Users user = persistUser("Keep", "Me");
        flushAndClear();

        assertStatus(HttpStatus.BAD_REQUEST, () -> service.updateProfile(
                profileOf(user, user.getEmail()),
                new UpdateUserProfileRequest("Emoji \uD83D\uDE00", "Surname")));
        flushAndClear();

        assertThat(findUser(user.getUuid()).getFirstName()).isEqualTo("Keep");
    }

    @Test
    void updateProfileForAMissingUserIsNotFound() {
        UserProfileDto ghost = new UserProfileDto(UUID.randomUUID(), "ghost@example.com", "Ghost", "User", null);

        assertStatus(HttpStatus.NOT_FOUND, () -> service.updateProfile(
                ghost, new UpdateUserProfileRequest("New", "Name")));
    }

    @Test
    void deleteAccountRemovesEverythingTheUserOwnedAndLeavesOtherUsersAlone() {
        Users leaving = persistUser("Leaving", "User");
        Users staying = persistUser("Staying", "User");
        Reactions like = reaction("Like");
        Reactions favourite = reaction("Favourite");

        // The leaving user's recipe, with everything that can hang off it.
        Recipes leavingRecipe = persistRecipe(leaving, "Leaving recipe");
        persistPhoto(leavingRecipe);
        persistStep(leavingRecipe);
        persistIngredient(leavingRecipe);
        persistComment(leavingRecipe, staying, null);
        persistReaction(leavingRecipe, staying, favourite);

        // The staying user's recipe, which the leaving user commented on and liked.
        Recipes stayingRecipe = persistRecipe(staying, "Staying recipe");
        RecipeComments leavingComment = persistComment(stayingRecipe, leaving, null);
        persistComment(stayingRecipe, staying, leavingComment);
        persistReaction(stayingRecipe, leaving, like);
        RecipeComments stayingComment = persistComment(stayingRecipe, staying, null);
        persistReaction(stayingRecipe, staying, like);
        flushAndClear();

        service.deleteAccount(leaving.getUuid());
        flushAndClear();

        assertThat(count("select count(u) from Users u where u.uuid = :uuid", leaving.getUuid())).isZero();
        assertThat(count("select count(r) from Recipes r where r.uuid = :uuid", leavingRecipe.getUuid())).isZero();
        assertThat(count("select count(p) from RecipePhotos p where p.recipe.uuid = :uuid", leavingRecipe.getUuid())).isZero();
        assertThat(count("select count(s) from RecipeSteps s where s.recipe.uuid = :uuid", leavingRecipe.getUuid())).isZero();
        assertThat(count("select count(i) from RecipeIngredients i where i.recipe.uuid = :uuid", leavingRecipe.getUuid())).isZero();
        assertThat(count("select count(c) from RecipeComments c where c.recipe.uuid = :uuid", leavingRecipe.getUuid())).isZero();
        assertThat(count("select count(r) from RecipeReactions r where r.recipe.uuid = :uuid", leavingRecipe.getUuid())).isZero();

        // On the staying user's recipe, only their own top-level comment and like are left. The reply
        // to the leaving user's comment goes too, or it would point at a deleted comment.
        assertThat(count("select count(u) from Users u where u.uuid = :uuid", staying.getUuid())).isEqualTo(1);
        assertThat(count("select count(r) from Recipes r where r.uuid = :uuid", stayingRecipe.getUuid())).isEqualTo(1);
        assertThat(entityManager
                .createQuery("select c.uuid from RecipeComments c where c.recipe.uuid = :uuid", UUID.class)
                .setParameter("uuid", stayingRecipe.getUuid())
                .getResultList())
                .containsExactly(stayingComment.getUuid());
        assertThat(entityManager
                .createQuery("select r.user.uuid from RecipeReactions r where r.recipe.uuid = :uuid", UUID.class)
                .setParameter("uuid", stayingRecipe.getUuid())
                .getResultList())
                .containsExactly(staying.getUuid());
    }

    @Test
    void deleteAccountWithNothingAttachedRemovesJustTheUser() {
        Users user = persistUser("Only", "User");
        flushAndClear();

        service.deleteAccount(user.getUuid());
        flushAndClear();

        assertThat(count("select count(u) from Users u where u.uuid = :uuid", user.getUuid())).isZero();
    }

    @Test
    void deleteAccountForAMissingUserIsNotFound() {
        UUID missing = UUID.randomUUID();

        assertStatus(HttpStatus.NOT_FOUND, () -> service.deleteAccount(missing));
    }

    private static void assertStatus(HttpStatus expected, Runnable call) {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(call::run)
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }

    private static UserProfileDto profileOf(Users user, String email) {
        return new UserProfileDto(user.getUuid(), email, user.getFirstName(), user.getSurname(), user.getCreatedAt());
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private long count(String jpql, UUID uuid) {
        return entityManager.createQuery(jpql, Long.class).setParameter("uuid", uuid).getSingleResult();
    }

    private Users findUser(UUID uuid) {
        return entityManager.createQuery("select u from Users u where u.uuid = :uuid", Users.class)
                .setParameter("uuid", uuid)
                .getSingleResult();
    }

    private Users persistUser(String firstName, String surname) {
        Users user = new Users();
        user.setEmail(UUID.randomUUID() + "@example.com");
        user.setPassword("not-a-real-hash");
        user.setFirstName(firstName);
        user.setSurname(surname);
        entityManager.persist(user);
        return user;
    }

    private Recipes persistRecipe(Users author, String title) {
        Recipes recipe = new Recipes();
        recipe.setCreatedByUser(author);
        recipe.setTitle(title);
        entityManager.persist(recipe);
        return recipe;
    }

    private void persistPhoto(Recipes recipe) {
        RecipePhotos photo = new RecipePhotos();
        photo.setRecipe(recipe);
        photo.setImageData(new byte[]{1, 2, 3});
        photo.setImageType(PNG_TYPE);
        photo.setOrderId(1);
        entityManager.persist(photo);
    }

    private void persistStep(Recipes recipe) {
        RecipeSteps step = new RecipeSteps();
        step.setRecipe(recipe);
        step.setInstruction("Mix");
        step.setOrderId(1);
        entityManager.persist(step);
    }

    private void persistIngredient(Recipes recipe) {
        Ingredients flour = entityManager
                .createQuery("select i from Ingredients i where i.name = 'All-Purpose Flour'", Ingredients.class)
                .getSingleResult();
        RecipeIngredients ingredient = new RecipeIngredients();
        ingredient.setRecipe(recipe);
        ingredient.setIngredient(flour);
        ingredient.setMeasurement("250g");
        entityManager.persist(ingredient);
    }

    private RecipeComments persistComment(Recipes recipe, Users author, RecipeComments parent) {
        RecipeComments comment = new RecipeComments();
        comment.setRecipe(recipe);
        comment.setCreatedByUser(author);
        comment.setParentComment(parent);
        comment.setValue("Nice");
        entityManager.persist(comment);
        return comment;
    }

    private Reactions reaction(String name) {
        return entityManager
                .createQuery("select r from Reactions r where r.name = :name", Reactions.class)
                .setParameter("name", name)
                .getSingleResult();
    }

    private void persistReaction(Recipes recipe, Users user, Reactions reaction) {
        RecipeReactions recipeReaction = new RecipeReactions();
        recipeReaction.setRecipe(recipe);
        recipeReaction.setUser(user);
        recipeReaction.setReaction(reaction);
        entityManager.persist(recipeReaction);
    }
}
