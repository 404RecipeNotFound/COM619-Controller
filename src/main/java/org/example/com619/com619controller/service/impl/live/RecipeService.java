package org.example.com619.com619controller.service.impl.live;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.example.com619.com619controller.dto.dto.recipe.RecipeDetailDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeIngredientDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipePhotoDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeStepDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeSummaryDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeDraftRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeIngredientRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest.UpsertRecipeStepRequest;
import org.example.com619.com619controller.entity.Ingredients;
import org.example.com619.com619controller.entity.Recipes;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.policy.RecipePolicy;
import org.example.com619.com619controller.repository.IngredientsRepository;
import org.example.com619.com619controller.repository.RecipeIngredientsRepository;
import org.example.com619.com619controller.repository.RecipePhotosRepository;
import org.example.com619.com619controller.repository.RecipeStepsRepository;
import org.example.com619.com619controller.repository.RecipesRepository;
import org.example.com619.com619controller.service.RecipeServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Database-backed recipes.
 */
@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "false", matchIfMissing = true)
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RecipeService implements RecipeServiceInterface {

    private final RecipesRepository recipesRepository;
    private final RecipeStepsRepository recipeStepsRepository;
    private final RecipeIngredientsRepository recipeIngredientsRepository;
    private final RecipePhotosRepository recipePhotosRepository;
    private final IngredientsRepository ingredientsRepository;
    private final EntityManager entityManager;

    @Override
    public RecipeDetailDto getRecipeByUuid(UUID recipeUuid, UUID currentUserId) {
        Recipes recipe = recipesRepository.findByUuid(recipeUuid).orElseThrow(this::recipeNotFound);
        boolean isRestricted = recipe.getIsDraft() || !recipe.getIsPublic();
        if (isRestricted && !isAuthor(recipe, currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Recipe is not accessible");
        }
        return toDto(recipe);
    }

    @Override
    public Page<RecipeSummaryDto> getOwnRecipes(UUID currentUserId, Pageable pageable) {
        return recipesRepository.findByAuthorUuid(currentUserId, pageable)
                .map(recipe -> new RecipeSummaryDto(
                        recipe.getUuid(),
                        recipe.getTitle(),
                        recipe.getDescription(),
                        recipe.getIsPublic(),
                        recipe.getIsDraft(),
                        recipe.getCreatedAt()
                ));
    }

    @Override
    @Transactional
    public RecipeDetailDto createRecipeDraft(UUID currentUserId, CreateRecipeDraftRequest request) {
        Users author = recipesRepository.findAuthorByUuid(currentUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        Recipes draft = new Recipes();
        draft.setCreatedByUser(author);
        draft.setTitle(RecipePolicy.titleOrDefault(request == null ? null : request.title()));
        draft.setDescription(request == null ? null : request.description());
        draft.setIsPublic(false);
        draft.setIsDraft(true);
        recipesRepository.saveAndFlush(draft);

        // The database sets createdAt, so read it back.
        entityManager.refresh(draft);
        return toDto(draft);
    }

    @Override
    @Transactional
    public RecipeDetailDto updateRecipe(UUID recipeUuid, UUID currentUserId, UpdateRecipeRequest request) {
        Recipes recipe = findOwnRecipeForUpdate(recipeUuid, currentUserId);
        RecipePolicy.validateUpdate(request);

        recipe.setTitle(RecipePolicy.titleOrDefault(request.title()));
        recipe.setDescription(request.description());
        recipe.setTimeToCook(request.timeToCook());
        recipe.setPreparationTime(request.preparationTime());
        recipe.setPortion(request.portion());
        recipe.setIsPublic(request.isPublic());
        recipe.setIsDraft(request.isDraft());

        replaceSteps(recipe, request.steps());
        replaceIngredients(recipe, request.ingredients());
        return toDto(recipe);
    }

    @Override
    @Transactional
    public void deleteRecipe(UUID recipeUuid, UUID currentUserId) {
        Recipes recipe = findOwnRecipeForUpdate(recipeUuid, currentUserId);
        recipesRepository.deleteReactions(recipe);
        recipesRepository.deleteComments(recipe);
        recipePhotosRepository.deleteAllImages(recipe.getId());
        recipePhotosRepository.deleteAllForRecipe(recipe);
        recipeIngredientsRepository.deleteAllForRecipe(recipe);
        recipeStepsRepository.deleteAllForRecipe(recipe);
        recipesRepository.delete(recipe);
    }

    // Steps and ingredients are deleted and inserted again, keeping their UUIDs. Updating them one
    // row at a time would break the unique constraints part way through, for example when two
    // steps swap places.

    private void replaceSteps(Recipes recipe, List<UpsertRecipeStepRequest> requested) {
        Set<UUID> existingUuids = recipeStepsRepository.findUuidsByRecipe(recipe);
        recipeStepsRepository.deleteAllForRecipe(recipe);
        for (UpsertRecipeStepRequest step : requested) {
            UUID uuid = existingOrNewUuid(step.uuid(), existingUuids, "Step does not belong to this recipe");
            recipeStepsRepository.insert(uuid, recipe, step.instruction().trim(), step.orderId());
        }
    }

    private void replaceIngredients(Recipes recipe, List<UpsertRecipeIngredientRequest> requested) {
        Set<UUID> existingUuids = recipeIngredientsRepository.findUuidsByRecipe(recipe);
        Map<UUID, Ingredients> ingredients = ingredientsRepository
                .findByUuidIn(requested.stream().map(UpsertRecipeIngredientRequest::ingredientUuid).toList())
                .stream()
                .collect(Collectors.toMap(Ingredients::getUuid, Function.identity()));

        recipeIngredientsRepository.deleteAllForRecipe(recipe);
        for (UpsertRecipeIngredientRequest row : requested) {
            Ingredients ingredient = ingredients.get(row.ingredientUuid());
            if (ingredient == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown ingredient");
            }
            UUID uuid = existingOrNewUuid(row.uuid(), existingUuids,
                    "Recipe ingredient does not belong to this recipe");
            recipeIngredientsRepository.insert(
                    uuid, recipe, ingredient, row.measurement().trim(), row.description());
        }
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

    private Recipes findOwnRecipeForUpdate(UUID recipeUuid, UUID currentUserId) {
        Recipes recipe = recipesRepository.findByUuidForUpdate(recipeUuid).orElseThrow(this::recipeNotFound);
        if (!isAuthor(recipe, currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the recipe author can change this recipe");
        }
        return recipe;
    }

    private boolean isAuthor(Recipes recipe, UUID currentUserId) {
        return recipe.getCreatedByUser().getUuid().equals(currentUserId);
    }

    private ResponseStatusException recipeNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found");
    }

    private RecipeDetailDto toDto(Recipes recipe) {
        return new RecipeDetailDto(
                recipe.getUuid(),
                recipe.getCreatedByUser().getUuid(),
                recipe.getTitle(),
                recipe.getDescription(),
                recipe.getTimeToCook(),
                recipe.getPreparationTime(),
                recipe.getPortion(),
                recipe.getIsPublic(),
                recipe.getIsDraft(),
                recipe.getCreatedAt(),
                recipeIngredientsRepository.findByRecipe(recipe).stream()
                        .map(row -> new RecipeIngredientDto(
                                row.getUuid(),
                                row.getIngredient().getUuid(),
                                row.getIngredient().getName(),
                                row.getMeasurement(),
                                row.getDescription()))
                        .toList(),
                recipePhotosRepository.findByRecipeOrderByOrderId(recipe).stream()
                        .map(photo -> new RecipePhotoDto(
                                photo.getUuid(), photo.getImageData(), photo.getImageType(),
                                photo.getOrderId(), photo.getCreatedAt()))
                        .toList(),
                recipeStepsRepository.findByRecipeOrderByOrderId(recipe).stream()
                        .map(step -> new RecipeStepDto(step.getUuid(), step.getInstruction(), step.getOrderId()))
                        .toList()
        );
    }
}
