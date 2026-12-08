package org.example.com619.com619controller.policy;

import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeIngredientRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeStepRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class RecipePolicyTest {

    private static final UUID ROW_UUID = UUID.randomUUID();
    private static final UUID INGREDIENT_UUID = UUID.randomUUID();
    private static final List<UpsertRecipeStepRequest> STEPS = List.of(step(null, "Mix", 1));
    private static final List<UpsertRecipeIngredientRequest> INGREDIENTS =
            List.of(ingredient(null, INGREDIENT_UUID, "100g"));

    @Test
    void acceptsCompletePublishedRecipe() {
        assertThatCode(() -> RecipePolicy.validateUpdate(request(10f, 5f, 4L, false, STEPS, INGREDIENTS)))
                .doesNotThrowAnyException();
    }

    @Test
    void acceptsEmptyDraft() {
        assertThatCode(() -> RecipePolicy.validateUpdate(request(null, null, null, true, List.of(), List.of())))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("incompletePublishedRecipes")
    void rejectsIncompletePublishedRecipe(String expectedMessage, UpdateRecipeRequest request) {
        assertBadRequest(request, expectedMessage);
    }

    static Stream<Arguments> incompletePublishedRecipes() {
        return Stream.of(
                arguments("at least one step", request(10f, 5f, 4L, false, List.of(), INGREDIENTS)),
                arguments("at least one ingredient", request(10f, 5f, 4L, false, STEPS, List.of())),
                arguments("needs a yield", request(10f, 5f, null, false, STEPS, INGREDIENTS)),
                arguments("needs a preparation time", request(10f, null, 4L, false, STEPS, INGREDIENTS)),
                arguments("needs a cooking time", request(null, 5f, 4L, false, STEPS, INGREDIENTS))
        );
    }

    @ParameterizedTest
    @ValueSource(floats = {0f, 1440f})
    void acceptsTimesAtTheLimits(float minutes) {
        assertThatCode(() -> RecipePolicy.validateUpdate(
                request(minutes, minutes, 4L, false, STEPS, INGREDIENTS))).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(floats = {-1f, 1441f, Float.NaN})
    void rejectsTimesOutsideTheLimitsEvenOnDrafts(float minutes) {
        assertBadRequest(request(minutes, null, null, true, List.of(), List.of()), "Cooking time");
        assertBadRequest(request(null, minutes, null, true, List.of(), List.of()), "Preparation time");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("malformedRequests")
    void rejectsMalformedRequest(String expectedMessage, UpdateRecipeRequest request) {
        assertBadRequest(request, expectedMessage);
    }

    static Stream<Arguments> malformedRequests() {
        return Stream.of(
                arguments("isDraft and isPublic", request(null, null, null, null, List.of(), List.of())),
                arguments("steps and ingredients", request(null, null, null, true, null, List.of())),
                arguments("steps and ingredients", request(null, null, null, true, List.of(), null)),
                arguments("Yield", request(null, null, 0L, true, List.of(), List.of())),
                arguments("needs an instruction", draftWithSteps(step(null, " ", 1))),
                arguments("needs an orderId", draftWithSteps(step(null, "Mix", null))),
                arguments("same orderId", draftWithSteps(step(null, "Mix", 1), step(null, "Bake", 1))),
                arguments("step was sent twice", draftWithSteps(step(ROW_UUID, "Mix", 1), step(ROW_UUID, "Bake", 2))),
                arguments("needs an ingredientUuid", draftWithIngredients(ingredient(null, null, "100g"))),
                arguments("needs a measurement", draftWithIngredients(ingredient(null, INGREDIENT_UUID, " "))),
                arguments("longer than 100",
                        draftWithIngredients(ingredient(null, INGREDIENT_UUID, "x".repeat(101)))),
                arguments("only be added to a recipe once", draftWithIngredients(
                        ingredient(null, INGREDIENT_UUID, "100g"), ingredient(null, INGREDIENT_UUID, "50g"))),
                arguments("ingredient was sent twice", draftWithIngredients(
                        ingredient(ROW_UUID, INGREDIENT_UUID, "100g"), ingredient(ROW_UUID, UUID.randomUUID(), "50g")))
        );
    }

    @Test
    void fallsBackToDefaultTitle() {
        assertThat(RecipePolicy.titleOrDefault(null)).isEqualTo("Untitled Recipe");
        assertThat(RecipePolicy.titleOrDefault("  ")).isEqualTo("Untitled Recipe");
        assertThat(RecipePolicy.titleOrDefault(" Scones ")).isEqualTo("Scones");
    }

    private static void assertBadRequest(UpdateRecipeRequest request, String expectedMessage) {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> RecipePolicy.validateUpdate(request))
                .satisfies(e -> {
                    assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(e.getReason()).contains(expectedMessage);
                });
    }

    private static UpdateRecipeRequest draftWithSteps(UpsertRecipeStepRequest... steps) {
        return request(null, null, null, true, List.of(steps), List.of());
    }

    private static UpdateRecipeRequest draftWithIngredients(UpsertRecipeIngredientRequest... ingredients) {
        return request(null, null, null, true, List.of(), List.of(ingredients));
    }

    private static UpdateRecipeRequest request(
            Float timeToCook, Float preparationTime, Long servings, Boolean isDraft,
            List<UpsertRecipeStepRequest> steps, List<UpsertRecipeIngredientRequest> ingredients
    ) {
        return new UpdateRecipeRequest(
                "Scones", null, timeToCook, preparationTime, servings, true, isDraft, steps, ingredients);
    }

    private static UpsertRecipeStepRequest step(UUID uuid, String instruction, Integer orderId) {
        return new UpsertRecipeStepRequest(uuid, instruction, orderId);
    }

    private static UpsertRecipeIngredientRequest ingredient(UUID uuid, UUID ingredientUuid, String measurement) {
        return new UpsertRecipeIngredientRequest(uuid, ingredientUuid, measurement, null);
    }
}
