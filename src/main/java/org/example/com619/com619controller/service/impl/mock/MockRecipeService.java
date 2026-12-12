package org.example.com619.com619controller.service.impl.mock;

import org.example.com619.com619controller.dto.dto.recipe.RecipeDetailDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeIngredientDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipePhotoDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeStepDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeSummaryDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeDraftRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeIngredientRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeStepRequest;
import org.example.com619.com619controller.policy.RecipePolicy;
import org.example.com619.com619controller.service.RecipeServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * In-memory recipes for local development and tests. Data is lost on restart.
 */
@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true")
public class MockRecipeService implements RecipeServiceInterface {

    private record RecipeRecord(
            UUID uuid,
            UUID authorUuid,
            String title,
            String description,
            Float timeToCook,
            Float preparationTime,
            Long portion,
            boolean isPublic,
            boolean isDraft,
            LocalDateTime createdAt,
            List<RecipeIngredientDto> ingredients,
            List<RecipePhotoDto> photos,
            List<RecipeStepDto> steps
    ) {
        private RecipeRecord withPhotos(List<RecipePhotoDto> newPhotos) {
            return new RecipeRecord(uuid, authorUuid, title, description, timeToCook, preparationTime, this.portion,
                    isPublic, isDraft, createdAt, ingredients, newPhotos, steps);
        }
    }

    private static final UUID FLOUR_UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
    private static final UUID BUTTER_UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440017");
    private static final UUID MIXED_SPICE_UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440038");

    // A few rows from the ingredients seed data, with the same UUIDs.
    private static final Map<UUID, String> INGREDIENT_NAMES = Map.of(
            FLOUR_UUID, "All-Purpose Flour",
            UUID.fromString("550e8400-e29b-41d4-a716-446655440008"), "Caster Sugar",
            BUTTER_UUID, "Unsalted Butter",
            UUID.fromString("550e8400-e29b-41d4-a716-446655440022"), "Large Eggs",
            MIXED_SPICE_UUID, "Mixed Spice"
    );

    private final Map<UUID, RecipeRecord> recipes = new ConcurrentHashMap<>();

    public MockRecipeService() {
        seedTestData();
    }

    private void seedTestData() {
        UUID authorUuid = UUID.fromString("22222222-2222-2222-2222-222222222222");
        LocalDateTime createdAt = LocalDateTime.of(2026, 1, 10, 9, 0);

        UUID publishedUuid = UUID.fromString("11111111-1111-1111-1111-111111111111");
        recipes.put(publishedUuid, new RecipeRecord(
                publishedUuid,
                authorUuid,
                "Spiced Shortbread",
                "Buttery shortbread with toasted mixed spice.",
                20f,
                15f,
                12L,
                true,
                false,
                createdAt,
                List.of(
                        new RecipeIngredientDto(UUID.fromString("77777777-7777-7777-7777-777777777771"),
                                FLOUR_UUID, INGREDIENT_NAMES.get(FLOUR_UUID), "250g", null),
                        new RecipeIngredientDto(UUID.fromString("77777777-7777-7777-7777-777777777772"),
                                BUTTER_UUID, INGREDIENT_NAMES.get(BUTTER_UUID), "175g", "Softened"),
                        new RecipeIngredientDto(UUID.fromString("77777777-7777-7777-7777-777777777773"),
                                MIXED_SPICE_UUID, INGREDIENT_NAMES.get(MIXED_SPICE_UUID), "1 tsp", null)
                ),
                List.of(),
                List.of(
                        new RecipeStepDto(UUID.fromString("88888888-8888-8888-8888-888888888881"),
                                "Toast the spice in a dry pan for 30 seconds.", 1),
                        new RecipeStepDto(UUID.fromString("88888888-8888-8888-8888-888888888882"),
                                "Rub everything together, then press into a tin.", 2),
                        new RecipeStepDto(UUID.fromString("88888888-8888-8888-8888-888888888883"),
                                "Bake at 170C until pale gold.", 3)
                )
        ));

        UUID draftUuid = UUID.fromString("66666666-6666-6666-6666-666666666666");
        recipes.put(draftUuid, new RecipeRecord(
                draftUuid, authorUuid, RecipePolicy.DEFAULT_TITLE, null, null, null, null,
                false, true, createdAt, List.of(), List.of(), List.of()
        ));
    }

    @Override
    public RecipeDetailDto getRecipeByUuid(UUID recipeUuid, UUID currentUserId) {
        RecipeRecord recipe = requireFound(recipes.get(recipeUuid));
        boolean isRestricted = recipe.isDraft() || !recipe.isPublic();
        if (isRestricted && !recipe.authorUuid().equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Recipe is not accessible");
        }
        return toDto(recipe);
    }

    @Override
    public Page<RecipeSummaryDto> getOwnRecipes(UUID currentUserId, Pageable pageable) {
        List<RecipeSummaryDto> own = recipes.values().stream()
                .filter(recipe -> recipe.authorUuid().equals(currentUserId))
                .sorted(Comparator.comparing(RecipeRecord::createdAt).reversed())
                .map(recipe -> new RecipeSummaryDto(
                        recipe.uuid(),
                        recipe.title(),
                        recipe.description(),
                        recipe.isPublic(),
                        recipe.isDraft(),
                        recipe.createdAt()
                ))
                .toList();
        int start = (int) Math.min(pageable.getOffset(), own.size());
        int end = Math.min(start + pageable.getPageSize(), own.size());
        return new PageImpl<>(own.subList(start, end), pageable, own.size());
    }

    @Override
    public RecipeDetailDto createRecipeDraft(UUID currentUserId, CreateRecipeDraftRequest request) {
        RecipeRecord draft = new RecipeRecord(
                UUID.randomUUID(),
                currentUserId,
                RecipePolicy.titleOrDefault(request == null ? null : request.title()),
                request == null ? null : request.description(),
                null,
                null,
                null,
                false,
                true,
                LocalDateTime.now(ZoneId.of("UTC")),
                List.of(),
                List.of(),
                List.of()
        );
        recipes.put(draft.uuid(), draft);
        return toDto(draft);
    }

    @Override
    public RecipeDetailDto updateRecipe(UUID recipeUuid, UUID currentUserId, UpdateRecipeRequest request) {
        // compute() makes the checks and the write one atomic step. If a check throws, nothing is changed.
        RecipeRecord updated = recipes.compute(recipeUuid, (uuid, stored) -> {
            RecipeRecord existing = requireFound(stored);
            requireAuthor(existing, currentUserId);
            RecipePolicy.validateUpdate(request);

            return new RecipeRecord(
                    existing.uuid(),
                    existing.authorUuid(),
                    RecipePolicy.titleOrDefault(request.title()),
                    request.description(),
                    request.timeToCook(),
                    request.preparationTime(),
                    request.portion(),
                    request.isPublic(),
                    request.isDraft(),
                    existing.createdAt(),
                    toIngredients(existing, request.ingredients()),
                    existing.photos(),
                    toSteps(existing, request.steps())
            );
        });
        return toDto(updated);
    }

    @Override
    public void deleteRecipe(UUID recipeUuid, UUID currentUserId) {
        recipes.compute(recipeUuid, (uuid, stored) -> {
            requireAuthor(requireFound(stored), currentUserId);
            return null; // removes the entry
        });
    }

    /**
     * Lets {@link MockRecipePhotoService} change a recipe's photos, with the same checks as any other update.
     *
     * @return the recipe's photos after the change
     */
    List<RecipePhotoDto> updatePhotos(
            UUID recipeUuid,
            UUID currentUserId,
            UnaryOperator<List<RecipePhotoDto>> change
    ) {
        return recipes.compute(recipeUuid, (uuid, stored) -> {
            RecipeRecord existing = requireFound(stored);
            requireAuthor(existing, currentUserId);
            return existing.withPhotos(change.apply(existing.photos()));
        }).photos();
    }

    private List<RecipeStepDto> toSteps(RecipeRecord existing, List<UpsertRecipeStepRequest> requested) {
        Set<UUID> existingUuids = existing.steps().stream().map(RecipeStepDto::uuid).collect(Collectors.toSet());
        return requested.stream()
                .map(step -> new RecipeStepDto(
                        existingOrNewUuid(step.uuid(), existingUuids, "Step does not belong to this recipe"),
                        step.instruction().trim(),
                        step.orderId()
                ))
                .sorted(Comparator.comparing(RecipeStepDto::orderId))
                .toList();
    }

    private List<RecipeIngredientDto> toIngredients(
            RecipeRecord existing,
            List<UpsertRecipeIngredientRequest> requested
    ) {
        Set<UUID> existingUuids = existing.ingredients().stream()
                .map(RecipeIngredientDto::uuid)
                .collect(Collectors.toSet());
        return requested.stream()
                .map(ingredient -> {
                    String name = INGREDIENT_NAMES.get(ingredient.ingredientUuid());
                    if (name == null) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown ingredient");
                    }
                    return new RecipeIngredientDto(
                            existingOrNewUuid(ingredient.uuid(), existingUuids,
                                    "Recipe ingredient does not belong to this recipe"),
                            ingredient.ingredientUuid(),
                            name,
                            ingredient.measurement().trim(),
                            ingredient.description()
                    );
                })
                .toList();
    }

    private UUID existingOrNewUuid(UUID requestedUuid, Set<UUID> existingUuids, String notFoundMessage) {
        if (requestedUuid == null) {
            return UUID.randomUUID();
        }
        if (!existingUuids.contains(requestedUuid)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, notFoundMessage);
        }
        return requestedUuid;
    }

    /**
     * Lets {@link MockRecipeCommentService} check who owns a recipe.
     */
    UUID getAuthorUuid(UUID recipeUuid) {
        return requireFound(recipes.get(recipeUuid)).authorUuid();
    }

    /**
     * Lets {@link MockUserStatsService} find the recipes of one author that other people can see.
     */
    List<RecipeDetailDto> getSharedRecipes(UUID authorUuid) {
        return recipes.values().stream()
                .filter(recipe -> recipe.authorUuid().equals(authorUuid) && recipe.isPublic() && !recipe.isDraft())
                .map(this::toDto)
                .toList();
    }

    private RecipeRecord requireFound(RecipeRecord recipe) {
        if (recipe == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found");
        }
        return recipe;
    }

    private void requireAuthor(RecipeRecord recipe, UUID currentUserId) {
        if (!recipe.authorUuid().equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the recipe author can change this recipe");
        }
    }

    private RecipeDetailDto toDto(RecipeRecord recipe) {
        return new RecipeDetailDto(
                recipe.uuid(),
                recipe.authorUuid(),
                recipe.title(),
                recipe.description(),
                recipe.timeToCook(),
                recipe.preparationTime(),
                recipe.portion(),
                recipe.isPublic(),
                recipe.isDraft(),
                recipe.createdAt(),
                recipe.ingredients(),
                recipe.photos(),
                recipe.steps()
        );
    }
}
