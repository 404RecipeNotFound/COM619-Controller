package org.example.com619.com619controller.policy;

import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeIngredientRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeStepRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Recipe rules shared by the mock and live services so both behave the same way.
 */
public final class RecipePolicy {

    public static final String DEFAULT_TITLE = "Untitled Recipe";

    // Preparation and cooking times are in minutes.
    public static final float MIN_TIME_MINUTES = 0;
    public static final float MAX_TIME_MINUTES = 24 * 60.0f;

    public static final long MIN_YIELD = 1;

    // Matches the length of recipe_ingredients.measurement.
    public static final int MAX_MEASUREMENT_LENGTH = 100;

    private RecipePolicy() {
    }

    /**
     * Recipes must have a title, so a missing one falls back to {@link #DEFAULT_TITLE}.
     */
    public static String titleOrDefault(String title) {
        return title == null || title.isBlank() ? DEFAULT_TITLE : title.trim();
    }

    /**
     * Checks every update rule that does not need stored data.
     *
     * @throws ResponseStatusException {@code 400 Bad Request} if a rule is broken
     */
    public static void validateUpdate(UpdateRecipeRequest request) {
        // An update replaces the whole recipe, so a missing list or flag is rejected rather than
        // guessed: guessing could delete every step or publish a draft by accident.
        require(request.isDraft() != null && request.isPublic() != null, "isDraft and isPublic are required");
        require(request.steps() != null && request.ingredients() != null, "steps and ingredients are required");

        validateTime(request.preparationTime(), "Preparation time");
        validateTime(request.timeToCook(), "Cooking time");
        require(request.portion() == null || request.portion() >= MIN_YIELD, "Yield must be at least " + MIN_YIELD);

        validateSteps(request.steps());
        validateIngredients(request.ingredients());

        if (Boolean.FALSE.equals(request.isDraft())) {
            validatePublishable(request);
        }
    }

    private static void validatePublishable(UpdateRecipeRequest request) {
        require(!request.steps().isEmpty(), "A published recipe needs at least one step");
        require(!request.ingredients().isEmpty(), "A published recipe needs at least one ingredient");
        require(request.portion() != null, "A published recipe needs a yield");
        require(request.preparationTime() != null, "A published recipe needs a preparation time");
        require(request.timeToCook() != null, "A published recipe needs a cooking time");
    }

    private static void validateTime(Float minutes, String label) {
        // Written as "inside the range" so that NaN is rejected too.
        require(minutes == null || (minutes >= MIN_TIME_MINUTES && minutes <= MAX_TIME_MINUTES),
                label + " must be between " + (int) MIN_TIME_MINUTES + " and " + (int) MAX_TIME_MINUTES + " minutes");
    }

    private static void validateSteps(List<UpsertRecipeStepRequest> steps) {
        Set<UUID> uuids = new HashSet<>();
        Set<Integer> positions = new HashSet<>();
        for (UpsertRecipeStepRequest step : steps) {
            require(step != null && step.instruction() != null && !step.instruction().isBlank(),
                    "Every step needs an instruction");
            require(step.orderId() != null, "Every step needs an orderId");
            require(positions.add(step.orderId()), "Two steps cannot have the same orderId");
            require(step.uuid() == null || uuids.add(step.uuid()), "The same step was sent twice");
        }
    }

    private static void validateIngredients(List<UpsertRecipeIngredientRequest> ingredients) {
        Set<UUID> uuids = new HashSet<>();
        Set<UUID> ingredientUuids = new HashSet<>();
        for (UpsertRecipeIngredientRequest ingredient : ingredients) {
            require(ingredient != null && ingredient.ingredientUuid() != null,
                    "Every ingredient needs an ingredientUuid");
            require(ingredient.measurement() != null && !ingredient.measurement().isBlank(),
                    "Every ingredient needs a measurement");
            require(ingredient.measurement().trim().length() <= MAX_MEASUREMENT_LENGTH,
                    "Measurements cannot be longer than " + MAX_MEASUREMENT_LENGTH + " characters");
            require(ingredientUuids.add(ingredient.ingredientUuid()),
                    "An ingredient can only be added to a recipe once");
            require(ingredient.uuid() == null || uuids.add(ingredient.uuid()),
                    "The same recipe ingredient was sent twice");
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }
}
