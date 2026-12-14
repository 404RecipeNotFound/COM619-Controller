package org.example.com619.com619controller.service.impl.mock;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.example.com619.com619controller.dto.dto.recipe.RecipeDetailDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeIngredientDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeStepDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeSummaryDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeDraftRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeIngredientRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeStepRequest;
import org.example.com619.com619controller.service.RecipeServiceInterface;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class MockRecipeServiceTest {

    private static final UUID PUBLISHED = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID DRAFT = UUID.fromString("66666666-6666-6666-6666-666666666666");
    private static final UUID AUTHOR = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID OTHER_USER = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID MISSING = UUID.fromString("99999999-9999-9999-9999-999999999999");
    private static final UUID SUGAR = UUID.fromString("550e8400-e29b-41d4-a716-446655440008");

    private final MockRecipeService service = new MockRecipeService();

    @Test
    void isOnlyActiveWhenTestDataIsEnabled() {
        ApplicationContextRunner runner = new ApplicationContextRunner().withUserConfiguration(MockRecipeService.class);

        runner.run(context -> assertThat(context).doesNotHaveBean(RecipeServiceInterface.class));
        runner.withPropertyValues("app.test-data.enabled=true")
                .run(context -> assertThat(context).hasSingleBean(RecipeServiceInterface.class));
    }

    @Test
    void anyoneCanViewPublishedPublicRecipe() {
        RecipeDetailDto recipe = service.getRecipeByUuid(PUBLISHED, OTHER_USER);

        assertThat(recipe.authorUuid()).isEqualTo(AUTHOR);
        assertThat(recipe.steps()).hasSize(3);
        assertThat(recipe.ingredients()).hasSize(3);
    }

    @Test
    void onlyAuthorCanViewDraft() {
        assertThat(service.getRecipeByUuid(DRAFT, AUTHOR).isDraft()).isTrue();
        assertStatus(HttpStatus.FORBIDDEN, () -> service.getRecipeByUuid(DRAFT, OTHER_USER));
    }

    @Test
    void onlyAuthorCanViewPrivateRecipe() {
        RecipeDetailDto recipe = service.getRecipeByUuid(PUBLISHED, AUTHOR);
        service.updateRecipe(PUBLISHED, AUTHOR, update(false, false, keepSteps(recipe), keepIngredients(recipe)));

        assertThat(service.getRecipeByUuid(PUBLISHED, AUTHOR).isPublic()).isFalse();
        assertStatus(HttpStatus.FORBIDDEN, () -> service.getRecipeByUuid(PUBLISHED, OTHER_USER));
    }

    @Test
    void ownRecipesIncludeDraftsAndOnlyTheUsersOwn() {
        assertThat(service.getOwnRecipes(AUTHOR, PageRequest.of(0, 10)).getContent())
                .extracting(RecipeSummaryDto::uuid)
                .containsExactlyInAnyOrder(PUBLISHED, DRAFT);
        assertThat(service.getOwnRecipes(OTHER_USER, PageRequest.of(0, 10)).getContent()).isEmpty();

        UUID created = service.createRecipeDraft(OTHER_USER, null).uuid();
        assertThat(service.getOwnRecipes(OTHER_USER, PageRequest.of(0, 10)).getContent())
                .extracting(RecipeSummaryDto::uuid)
                .containsExactly(created);
    }

    @Test
    void ownRecipesArePaged() {
        Page<RecipeSummaryDto> first = service.getOwnRecipes(AUTHOR, PageRequest.of(0, 1));
        Page<RecipeSummaryDto> past = service.getOwnRecipes(AUTHOR, PageRequest.of(5, 1));

        assertThat(first.getContent()).hasSize(1);
        assertThat(first.getTotalElements()).isEqualTo(2);
        assertThat(past.getContent()).isEmpty();
    }

    @Test
    void createsPrivateDraftWithoutRequestBody() {
        RecipeDetailDto created = service.createRecipeDraft(OTHER_USER, null);

        assertThat(created.title()).isEqualTo("Untitled Recipe");
        assertThat(created.authorUuid()).isEqualTo(OTHER_USER);
        assertThat(created.isDraft()).isTrue();
        assertThat(created.isPublic()).isFalse();
        assertThat(created.createdAt()).isNotNull();
        assertThat(created.steps()).isEmpty();
        assertThat(created.ingredients()).isEmpty();
        assertThat(created.photos()).isEmpty();
        assertThat(service.getRecipeByUuid(created.uuid(), OTHER_USER)).isEqualTo(created);
    }

    @Test
    void createsDraftWithTitleAndDescription() {
        RecipeDetailDto created =
                service.createRecipeDraft(AUTHOR, new CreateRecipeDraftRequest("Scones", "Plain scones"));

        assertThat(created.title()).isEqualTo("Scones");
        assertThat(created.description()).isEqualTo("Plain scones");
    }

    @Test
    void updateAddsChangesReordersAndRemovesRows() {
        RecipeDetailDto before = service.getRecipeByUuid(PUBLISHED, AUTHOR);
        RecipeStepDto first = before.steps().get(0);
        RecipeStepDto second = before.steps().get(1);
        RecipeIngredientDto flour = before.ingredients().get(0);

        RecipeDetailDto after = service.updateRecipe(PUBLISHED, AUTHOR, update(true, false,
                List.of(
                        new UpsertRecipeStepRequest(first.uuid(), first.instruction(), 2),
                        new UpsertRecipeStepRequest(second.uuid(), "Changed", 1),
                        new UpsertRecipeStepRequest(null, "New", 3)),
                List.of(
                        new UpsertRecipeIngredientRequest(flour.uuid(), flour.ingredientUuid(), "300g", null),
                        new UpsertRecipeIngredientRequest(null, SUGAR, "80g", null))));

        assertThat(after.steps()).extracting(RecipeStepDto::instruction)
                .containsExactly("Changed", first.instruction(), "New");
        assertThat(after.steps()).extracting(RecipeStepDto::uuid)
                .startsWith(second.uuid(), first.uuid()).doesNotContainNull();
        assertThat(after.ingredients()).extracting(RecipeIngredientDto::ingredientName)
                .containsExactly("All-Purpose Flour", "Caster Sugar");
        assertThat(after.ingredients().get(0).uuid()).isEqualTo(flour.uuid());
        assertThat(after.ingredients().get(0).measurement()).isEqualTo("300g");
        assertThat(after.createdAt()).isEqualTo(before.createdAt());
        assertThat(service.getRecipeByUuid(PUBLISHED, AUTHOR)).isEqualTo(after);
    }

    @Test
    void publishingIncompleteDraftFailsAndLeavesItUnchanged() {
        RecipeDetailDto before = service.getRecipeByUuid(DRAFT, AUTHOR);

        assertStatus(HttpStatus.BAD_REQUEST,
                () -> service.updateRecipe(DRAFT, AUTHOR, update(true, false, List.of(), List.of())));
        assertThat(service.getRecipeByUuid(DRAFT, AUTHOR)).isEqualTo(before);
    }

    @Test
    void publishedDraftBecomesVisibleToOthers() {
        service.updateRecipe(DRAFT, AUTHOR, update(true, false,
                List.of(new UpsertRecipeStepRequest(null, "Mix", 1)),
                List.of(new UpsertRecipeIngredientRequest(null, SUGAR, "80g", null))));

        assertThat(service.getRecipeByUuid(DRAFT, OTHER_USER).isDraft()).isFalse();
    }

    @Test
    void updateRejectsRowsFromAnotherRecipeAndUnknownIngredients() {
        UUID otherStep = service.getRecipeByUuid(PUBLISHED, AUTHOR).steps().get(0).uuid();
        UUID otherIngredient = service.getRecipeByUuid(PUBLISHED, AUTHOR).ingredients().get(0).uuid();

        assertStatus(HttpStatus.BAD_REQUEST, () -> service.updateRecipe(DRAFT, AUTHOR, update(false, true,
                List.of(new UpsertRecipeStepRequest(otherStep, "Mix", 1)), List.of())));
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.updateRecipe(DRAFT, AUTHOR, update(false, true,
                List.of(), List.of(new UpsertRecipeIngredientRequest(otherIngredient, SUGAR, "80g", null)))));
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.updateRecipe(DRAFT, AUTHOR, update(false, true,
                List.of(), List.of(new UpsertRecipeIngredientRequest(null, MISSING, "80g", null)))));
    }

    @Test
    void onlyAuthorCanUpdateOrDelete() {
        assertStatus(HttpStatus.FORBIDDEN, () -> service.updateRecipe(
                PUBLISHED, OTHER_USER, update(true, true, List.of(), List.of())));
        assertStatus(HttpStatus.FORBIDDEN, () -> service.deleteRecipe(PUBLISHED, OTHER_USER));
        assertThat(service.getRecipeByUuid(PUBLISHED, OTHER_USER).title()).isEqualTo("Spiced Shortbread");
    }

    @Test
    void deleteRemovesRecipe() {
        service.deleteRecipe(PUBLISHED, AUTHOR);

        assertStatus(HttpStatus.NOT_FOUND, () -> service.getRecipeByUuid(PUBLISHED, AUTHOR));
    }

    @Test
    void missingRecipeIsNotFound() {
        assertStatus(HttpStatus.NOT_FOUND, () -> service.getRecipeByUuid(MISSING, AUTHOR));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.updateRecipe(
                MISSING, AUTHOR, update(true, true, List.of(), List.of())));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.deleteRecipe(MISSING, AUTHOR));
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
