package org.example.com619.com619controller.service.impl.live;

import org.example.com619.com619controller.dto.dto.recipe.RecipeCommentDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeDetailDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeReactionsDto;
import org.example.com619.com619controller.dto.dto.user.UserProfileDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeCommentRequest;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeDraftRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeIngredientRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeStepRequest;
import org.example.com619.com619controller.dto.request.user.UpdateUserProfileRequest;
import org.example.com619.com619controller.entity.ReactionType;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.IngredientsRepository;
import org.example.com619.com619controller.service.impl.UsersService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Runs profile updates and account deletion against a real Postgres database in a container. The
 * database has no cascade rules, so deleting an account depends on UsersRepository's delete queries
 * running in the right order; only a real database checks the foreign keys. All test data is made
 * through the app's own services, and each test deletes any accounts it made that are still there.
 */
@SpringBootTest
@Testcontainers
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
    private UsersService usersService;
    @Autowired
    private RecipeService recipeService;
    @Autowired
    private RecipePhotoService recipePhotoService;
    @Autowired
    private RecipeCommentService recipeCommentService;
    @Autowired
    private RecipeReactionService recipeReactionService;
    // No service lists ingredients, so a seeded one is looked up here for the recipes' ingredient lists.
    @Autowired
    private IngredientsRepository ingredientsRepository;

    private final List<UUID> createdUsers = new ArrayList<>();

    @AfterEach
    void deleteCreatedUsers() {
        for (UUID uuid : createdUsers) {
            // Some tests have already deleted their user.
            if (findUser(uuid) != null) {
                service.deleteAccount(uuid);
            }
        }
    }

    @Test
    void updateProfileTrimsAndSavesTheNames() {
        Users user = persistUser("Before", "Update");

        UserProfileDto result = service.updateProfile(
                profileOf(user, "stale@example.com"),
                new UpdateUserProfileRequest("  Zoë Li  ", "  O'Connor "));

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
        UserProfileDto profile = profileOf(user, user.getEmail());
        UpdateUserProfileRequest emojiName = new UpdateUserProfileRequest("Emoji \uD83D\uDE00", "Surname");

        assertStatus(HttpStatus.BAD_REQUEST, () -> service.updateProfile(profile, emojiName));

        assertThat(findUser(user.getUuid()).getFirstName()).isEqualTo("Keep");
    }

    @Test
    void updateProfileForAMissingUserIsNotFound() {
        UserProfileDto ghost = new UserProfileDto(UUID.randomUUID(), "ghost@example.com", "Ghost", "User", null);
        UpdateUserProfileRequest request = new UpdateUserProfileRequest("New", "Name");

        assertStatus(HttpStatus.NOT_FOUND, () -> service.updateProfile(ghost, request));
    }

    @Test
    void deleteAccountRemovesEverythingTheUserOwnedAndLeavesOtherUsersAlone() {
        Users leaving = persistUser("Leaving", "User");
        Users staying = persistUser("Staying", "User");

        // The leaving user's recipe (which comes with a step and an ingredient), with a photo, a
        // comment and a favourite from the staying user.
        RecipeDetailDto leavingRecipe = persistRecipe(leaving, "Leaving recipe");
        addPhoto(leavingRecipe, leaving);
        comment(leavingRecipe, staying, null);
        react(leavingRecipe, staying, ReactionType.FAVOURITE);

        // The staying user's recipe, which the leaving user commented on and liked.
        RecipeDetailDto stayingRecipe = persistRecipe(staying, "Staying recipe");
        RecipeCommentDto leavingComment = comment(stayingRecipe, leaving, null);
        comment(stayingRecipe, staying, leavingComment);
        react(stayingRecipe, leaving, ReactionType.LIKE);
        RecipeCommentDto stayingComment = comment(stayingRecipe, staying, null);
        react(stayingRecipe, staying, ReactionType.LIKE);

        service.deleteAccount(leaving.getUuid());

        assertThat(findUser(leaving.getUuid())).isNull();
        // The database has no cascades, so the recipe can only go once its photo, step, ingredient,
        // comment and reaction are gone; the foreign keys would block deleting it otherwise.
        assertStatus(HttpStatus.NOT_FOUND,
                () -> recipeService.getRecipeByUuid(leavingRecipe.uuid(), staying.getUuid()));

        // On the staying user's recipe, only their own top-level comment and like are left. The reply
        // to the leaving user's comment goes too, or it would point at a deleted comment.
        assertThat(findUser(staying.getUuid())).isNotNull();
        assertThat(recipeService.getRecipeByUuid(stayingRecipe.uuid(), staying.getUuid()).uuid())
                .isEqualTo(stayingRecipe.uuid());
        List<RecipeCommentDto> comments =
                recipeCommentService.getCommentsForRecipe(stayingRecipe.uuid(), staying.getUuid());
        assertThat(comments).extracting(RecipeCommentDto::uuid).containsExactly(stayingComment.uuid());
        assertThat(comments.get(0).replies()).isEmpty();
        RecipeReactionsDto reactions = recipeReactionService.getReactions(stayingRecipe.uuid(), staying.getUuid());
        assertThat(reactions.likesCount()).isEqualTo(1L);
        assertThat(reactions.isLiked()).isTrue();
        assertThat(reactions.favouritesCount()).isZero();
    }

    @Test
    void deleteAccountWithNothingAttachedRemovesJustTheUser() {
        Users user = persistUser("Only", "User");

        service.deleteAccount(user.getUuid());

        assertThat(findUser(user.getUuid())).isNull();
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

    /** Reads the user back from the database, or returns null if there is no such user. */
    private Users findUser(UUID uuid) {
        return usersService.findAll().stream()
                .filter(user -> user.getUuid().equals(uuid))
                .findFirst()
                .orElse(null);
    }

    private Users persistUser(String firstName, String surname) {
        Users user = new Users();
        user.setEmail(UUID.randomUUID() + "@example.com");
        user.setPassword("Test-Password-1");
        user.setFirstName(firstName);
        user.setSurname(surname);
        Users created = usersService.createUser(user);
        createdUsers.add(created.getUuid());
        return created;
    }

    /** Creates a draft, then publishes it with one step and one ingredient, as the recipe editor does. */
    private RecipeDetailDto persistRecipe(Users author, String title) {
        RecipeDetailDto draft = recipeService.createRecipeDraft(
                author.getUuid(), new CreateRecipeDraftRequest(title, null));
        UUID ingredientUuid = ingredientsRepository.findAll().get(0).getUuid();
        UpdateRecipeRequest publish = new UpdateRecipeRequest(
                title, null, 30f, 10f, 4L, true, false,
                List.of(new UpsertRecipeStepRequest(null, "Mix", 1)),
                List.of(new UpsertRecipeIngredientRequest(null, ingredientUuid, "250g", null)));
        return recipeService.updateRecipe(draft.uuid(), author.getUuid(), publish);
    }

    private void addPhoto(RecipeDetailDto recipe, Users author) {
        recipePhotoService.addPhoto(recipe.uuid(), author.getUuid(), png());
    }

    private RecipeCommentDto comment(RecipeDetailDto recipe, Users author, RecipeCommentDto parent) {
        return recipeCommentService.addComment(recipe.uuid(), author.getUuid(),
                new CreateRecipeCommentRequest("Nice", parent == null ? null : parent.uuid()));
    }

    private void react(RecipeDetailDto recipe, Users user, ReactionType type) {
        recipeReactionService.addReaction(recipe.uuid(), user.getUuid(), type);
    }

    /** A tiny PNG; the photo service decodes uploads, so the bytes must be a real image. */
    private static byte[] png() {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
