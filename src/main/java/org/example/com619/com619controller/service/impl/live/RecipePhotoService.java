package org.example.com619.com619controller.service.impl.live;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.example.com619.com619controller.dto.dto.recipe.RecipePhotoDto;
import org.example.com619.com619controller.entity.RecipePhotos;
import org.example.com619.com619controller.entity.Recipes;
import org.example.com619.com619controller.policy.RecipePhotoPolicy;
import org.example.com619.com619controller.repository.RecipePhotosRepository;
import org.example.com619.com619controller.repository.RecipesRepository;
import org.example.com619.com619controller.service.RecipePhotoServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * Database-backed recipe photos.
 */
@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "false", matchIfMissing = true)
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RecipePhotoService implements RecipePhotoServiceInterface {

    private final RecipesRepository recipesRepository;
    private final RecipePhotosRepository recipePhotosRepository;
    private final EntityManager entityManager;
    private final MeterRegistry meterRegistry;

    /** {@inheritDoc} */
    @Override
    @Transactional
    public RecipePhotoDto addPhoto(UUID recipeUuid, UUID currentUserId, byte[] imageData) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            return addPhotoAndRecordSuccess(recipeUuid, currentUserId, imageData);
        } finally {
            sample.stop(meterRegistry.timer("recipe.photo.upload.duration"));
        }
    }

    private RecipePhotoDto addPhotoAndRecordSuccess(UUID recipeUuid, UUID currentUserId, byte[] imageData) {
        // The recipe stays locked until this finishes, so photos uploaded at the same time
        // cannot take the same position or go over the limit.
        Recipes recipe = findOwnRecipeForUpdate(recipeUuid, currentUserId);
        RecipePhotoPolicy.StrippedPhoto stripped = RecipePhotoPolicy.stripMetadata(imageData);
        RecipePhotoPolicy.validateCanAddPhoto(recipePhotosRepository.countByRecipe(recipe));

        RecipePhotos photo = new RecipePhotos();
        photo.setRecipe(recipe);
        photo.setImageData(stripped.imageData());
        photo.setImageType(stripped.imageType());
        photo.setOrderId(recipePhotosRepository.findLastOrderId(recipe) + 1);
        recipePhotosRepository.saveAndFlush(photo);

        // The database sets createdAt, so read it back.
        entityManager.refresh(photo);
        meterRegistry.counter("recipe.photo.uploaded.count").increment();
        return new RecipePhotoDto(
                photo.getUuid(), photo.getImageData(), photo.getImageType(), photo.getOrderId(), photo.getCreatedAt());
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public void deletePhoto(UUID recipeUuid, UUID photoUuid, UUID currentUserId) {
        Recipes recipe = findOwnRecipeForUpdate(recipeUuid, currentUserId);
        recipePhotosRepository.deleteImage(recipe.getId(), photoUuid);
        if (recipePhotosRepository.deletePhoto(recipe, photoUuid) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo not found");
        }
    }

    /**
     * Loads and locks a recipe, requiring the current user to be its author.
     *
     * @param recipeUuid unique identifier of the recipe
     * @param currentUserId unique identifier of the requesting user
     * @return the locked recipe owned by the current user
     * @throws ResponseStatusException with {@code 404 Not Found} if the recipe does not exist
     * @throws ResponseStatusException with {@code 403 Forbidden} if the user is not its author
     */
    private Recipes findOwnRecipeForUpdate(UUID recipeUuid, UUID currentUserId) {
        Recipes recipe = recipesRepository.findByUuidForUpdate(recipeUuid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found"));
        if (!recipe.getCreatedByUser().getUuid().equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the recipe author can change this recipe");
        }
        return recipe;
    }
}
