package org.example.com619.com619controller.service.impl.live;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.persistence.EntityManager;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.example.com619.com619controller.dto.dto.recipe.RecipeDetailDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeIngredientDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeStepDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeSummaryDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeDraftRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeIngredientRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeStepRequest;
import org.example.com619.com619controller.entity.Ingredients;
import org.example.com619.com619controller.entity.Reactions;
import org.example.com619.com619controller.entity.RecipeComments;
import org.example.com619.com619controller.entity.RecipePhotos;
import org.example.com619.com619controller.entity.RecipeReactions;
import org.example.com619.com619controller.entity.Recipes;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.IngredientsRepository;
import org.example.com619.com619controller.repository.RecipesRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.example.com619.com619controller.policy.RecipePhotoPolicy.PNG_TYPE;

/**
 * Runs against the real database. Every test is rolled back.
 */
@SpringBootTest
@Transactional
class RecipeServiceTest {

    @Autowired
    private RecipeService service;
    @Autowired
    private RecipesRepository recipesRepository;
    @Autowired
    private IngredientsRepository ingredientsRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private MeterRegistry meterRegistry;

    private Users author;
    private UUID authorUuid;
    private UUID otherUuid;
    private Ingredients flour;
    private Ingredients sugar;

    @BeforeEach
    void setUp() {
        author = persistUser();
        authorUuid = author.getUuid();
        otherUuid = persistUser().getUuid();
        flour = seededIngredient("550e8400-e29b-41d4-a716-446655440001");
        sugar = seededIngredient("550e8400-e29b-41d4-a716-446655440008");
    }

    @Test
    void createsPrivateDraft() {
        double draftsBefore = meterRegistry.counter("recipe.draft.created.count").count();
        RecipeDetailDto created = service.createRecipeDraft(authorUuid, null);

        assertThat(meterRegistry.counter("recipe.draft.created.count").count()).isEqualTo(draftsBefore + 1);
        assertThat(created.title()).isEqualTo("Untitled Recipe");
        assertThat(created.authorUuid()).isEqualTo(authorUuid);
        assertThat(created.isDraft()).isTrue();
        assertThat(created.isPublic()).isFalse();
        assertThat(created.createdAt()).isNotNull();
        assertThat(reload(created.uuid())).isEqualTo(created);
    }

    @Test
    void createKeepsTitleAndRejectsUnknownUser() {
        assertThat(service.createRecipeDraft(authorUuid, new CreateRecipeDraftRequest("Scones", "Plain")).title())
                .isEqualTo("Scones");
        assertStatus(HttpStatus.UNAUTHORIZED, () -> service.createRecipeDraft(UUID.randomUUID(), null));
    }

    @Test
    void publishedRecipeIsVisibleToOthersButDraftAndPrivateAreNot() {
        UUID draft = service.createRecipeDraft(authorUuid, null).uuid();
        assertStatus(HttpStatus.FORBIDDEN, () -> service.getRecipeByUuid(draft, otherUuid));

        double publicationsBefore = meterRegistry.counter("recipe.published.count").count();
        RecipeDetailDto published = publishedRecipe();
        assertThat(meterRegistry.counter("recipe.published.count").count()).isEqualTo(publicationsBefore + 1);
        assertThat(service.getRecipeByUuid(published.uuid(), otherUuid)).isEqualTo(published);

        service.updateRecipe(published.uuid(), authorUuid,
                update(false, false, keepSteps(published), keepIngredients(published)));
        assertStatus(HttpStatus.FORBIDDEN, () -> service.getRecipeByUuid(published.uuid(), otherUuid));
    }

    @Test
    void ownRecipesIncludeDraftsAndPrivateButNotOtherUsers() {
        UUID draft = service.createRecipeDraft(authorUuid, null).uuid();
        UUID published = publishedRecipe().uuid();
        UUID others = service.createRecipeDraft(otherUuid, null).uuid();
        entityManager.flush();

        Page<RecipeSummaryDto> own = service.getOwnRecipes(authorUuid, PageRequest.of(0, 10));

        assertThat(own.getContent()).extracting(RecipeSummaryDto::uuid)
                .containsExactlyInAnyOrder(draft, published)
                .doesNotContain(others);
        assertThat(own.getContent()).filteredOn(RecipeSummaryDto::isDraft).hasSize(1);
        assertThat(service.getOwnRecipes(authorUuid, PageRequest.of(0, 1)).getTotalElements()).isEqualTo(2);
    }

    @Test
    void swapsStepsAndIngredientsWithoutChangingUuids() {
        RecipeDetailDto before = publishedRecipe();
        RecipeStepDto mix = before.steps().get(0);
        RecipeStepDto bake = before.steps().get(1);
        RecipeIngredientDto first = before.ingredients().get(0);
        RecipeIngredientDto second = before.ingredients().get(1);

        service.updateRecipe(before.uuid(), authorUuid, update(true, false,
                List.of(new UpsertRecipeStepRequest(mix.uuid(), "Mix", 2),
                        new UpsertRecipeStepRequest(bake.uuid(), "Bake", 1)),
                List.of(new UpsertRecipeIngredientRequest(first.uuid(), second.ingredientUuid(), "1g", null),
                        new UpsertRecipeIngredientRequest(second.uuid(), first.ingredientUuid(), "2g", null))));

        RecipeDetailDto after = reload(before.uuid());
        assertThat(after.steps()).extracting(RecipeStepDto::uuid).containsExactly(bake.uuid(), mix.uuid());
        assertThat(after.ingredients()).extracting(RecipeIngredientDto::uuid)
                .containsExactly(first.uuid(), second.uuid());
        assertThat(after.ingredients()).extracting(RecipeIngredientDto::ingredientName)
                .containsExactly("Caster Sugar", "All-Purpose Flour");
    }

    @Test
    void updateAddsAndRemovesRowsAndKeepsPhotos() {
        RecipeDetailDto before = publishedRecipe();
        persistPhoto(before.uuid());

        RecipeDetailDto after = service.updateRecipe(before.uuid(), authorUuid, update(true, false,
                List.of(new UpsertRecipeStepRequest(null, "Only step", 1)),
                List.of(new UpsertRecipeIngredientRequest(null, sugar.getUuid(), "80g", "Sifted"))));

        assertThat(after.title()).isEqualTo("Updated");
        assertThat(after.steps()).extracting(RecipeStepDto::instruction).containsExactly("Only step");
        assertThat(after.ingredients()).extracting(RecipeIngredientDto::description).containsExactly("Sifted");
        assertThat(after.photos()).hasSize(1);
        assertThat(after.photos().get(0).imageData()).containsExactly(1, 2, 3);
        assertThat(reload(before.uuid()).steps()).isEqualTo(after.steps());
    }

    @Test
    void updateRejectsBrokenRulesForeignRowsAndUnknownIngredients() {
        RecipeDetailDto other = publishedRecipe();
        UUID draft = service.createRecipeDraft(authorUuid, null).uuid();

        assertStatus(HttpStatus.BAD_REQUEST, () -> service.updateRecipe(
                draft, authorUuid, update(true, false, List.of(), List.of())));
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.updateRecipe(
                draft, authorUuid, update(false, true, keepSteps(other), List.of())));
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.updateRecipe(
                draft, authorUuid, update(false, true, List.of(), keepIngredients(other))));
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.updateRecipe(
                draft, authorUuid, update(false, true, List.of(),
                        List.of(new UpsertRecipeIngredientRequest(null, UUID.randomUUID(), "1g", null)))));
    }

    @Test
    void deleteRemovesRecipeAndEverythingAttached() {
        UUID uuid = publishedRecipe().uuid();
        double deletionsBefore = meterRegistry.counter("recipe.deleted.count").count();
        Recipes recipe = recipesRepository.findByUuid(uuid).orElseThrow();
        persistPhoto(uuid);
        RecipeComments comment = persistComment(recipe, null);
        persistComment(recipe, comment);
        persistReaction(recipe);
        // Start the delete with an empty session, as a real request would.
        entityManager.flush();
        entityManager.clear();

        service.deleteRecipe(uuid, authorUuid);
        assertThat(meterRegistry.counter("recipe.deleted.count").count()).isEqualTo(deletionsBefore + 1);
        entityManager.flush();
        entityManager.clear();

        assertStatus(HttpStatus.NOT_FOUND, () -> service.getRecipeByUuid(uuid, authorUuid));
    }

    @Test
    void onlyAuthorCanUpdateOrDelete() {
        UUID uuid = publishedRecipe().uuid();

        assertStatus(HttpStatus.FORBIDDEN, () -> service.updateRecipe(
                uuid, otherUuid, update(true, true, List.of(), List.of())));
        assertStatus(HttpStatus.FORBIDDEN, () -> service.deleteRecipe(uuid, otherUuid));
    }

    @Test
    void missingRecipeIsNotFound() {
        UUID missing = UUID.randomUUID();

        assertStatus(HttpStatus.NOT_FOUND, () -> service.getRecipeByUuid(missing, authorUuid));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.updateRecipe(
                missing, authorUuid, update(true, true, List.of(), List.of())));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.deleteRecipe(missing, authorUuid));
    }

    private RecipeDetailDto publishedRecipe() {
        UUID uuid = service.createRecipeDraft(authorUuid, null).uuid();
        return service.updateRecipe(uuid, authorUuid, update(true, false,
                List.of(new UpsertRecipeStepRequest(null, "Mix", 1), new UpsertRecipeStepRequest(null, "Bake", 2)),
                List.of(new UpsertRecipeIngredientRequest(null, flour.getUuid(), "250g", null),
                        new UpsertRecipeIngredientRequest(null, sugar.getUuid(), "80g", null))));
    }

    private RecipeDetailDto reload(UUID uuid) {
        entityManager.flush();
        entityManager.clear();
        return service.getRecipeByUuid(uuid, authorUuid);
    }

    private Users persistUser() {
        Users user = new Users();
        user.setEmail(UUID.randomUUID() + "@example.com");
        user.setPassword("not-a-real-hash");
        user.setFirstName("Test");
        user.setSurname("User");
        entityManager.persist(user);
        return user;
    }

    private Ingredients seededIngredient(String uuid) {
        return ingredientsRepository.findByUuidIn(List.of(UUID.fromString(uuid))).get(0);
    }

    private void persistPhoto(UUID recipeUuid) {
        RecipePhotos photo = new RecipePhotos();
        photo.setRecipe(recipesRepository.findByUuid(recipeUuid).orElseThrow());
        photo.setImageData(new byte[]{1, 2, 3});
        photo.setImageType(PNG_TYPE);
        photo.setOrderId(1);
        entityManager.persist(photo);
    }

    private RecipeComments persistComment(Recipes recipe, RecipeComments parent) {
        RecipeComments comment = new RecipeComments();
        comment.setRecipe(recipe);
        comment.setCreatedByUser(author);
        comment.setParentComment(parent);
        comment.setValue("Nice");
        entityManager.persist(comment);
        return comment;
    }

    private void persistReaction(Recipes recipe) {
        Reactions reaction = entityManager
                .createQuery("select r from Reactions r where r.name = 'Like'", Reactions.class)
                .getSingleResult();
        RecipeReactions recipeReaction = new RecipeReactions();
        recipeReaction.setRecipe(recipe);
        recipeReaction.setUser(author);
        recipeReaction.setReaction(reaction);
        entityManager.persist(recipeReaction);
    }

    private static void assertStatus(HttpStatus expected, ThrowingCallable call) {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(call)
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }

    private static UpdateRecipeRequest update(
            boolean isPublic, boolean isDraft,
            List<UpsertRecipeStepRequest> steps, List<UpsertRecipeIngredientRequest> ingredients
    ) {
        return new UpdateRecipeRequest("Updated", "Description", 20f, 15f, 12L, isPublic, isDraft, steps, ingredients);
    }

    private static List<UpsertRecipeStepRequest> keepSteps(RecipeDetailDto recipe) {
        return recipe.steps().stream()
                .map(s -> new UpsertRecipeStepRequest(s.uuid(), s.instruction(), s.orderId()))
                .toList();
    }

    private static List<UpsertRecipeIngredientRequest> keepIngredients(RecipeDetailDto recipe) {
        return recipe.ingredients().stream()
                .map(i -> new UpsertRecipeIngredientRequest(
                        i.uuid(), i.ingredientUuid(), i.measurement(), i.description()))
                .toList();
    }
}
