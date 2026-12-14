package org.example.com619.com619controller.service.impl.mock;

import org.example.com619.com619controller.dto.dto.recipe.RecipePhotoDto;
import org.example.com619.com619controller.policy.RecipePhotoPolicy;
import org.example.com619.com619controller.service.RecipePhotoServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * In-memory photos for local development and tests. They are stored with the recipes in
 * {@link MockRecipeService}, so they also appear when a recipe is fetched.
 */
@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true")
public class MockRecipePhotoService implements RecipePhotoServiceInterface {

    /** Mock recipe service that stores the in-memory photo lists. */
    private final MockRecipeService recipeService;

    /**
     * Creates the photo service backed by the mock recipe store.
     *
     * @param recipeService in-memory recipe service
     */
    public MockRecipePhotoService(MockRecipeService recipeService) {
        this.recipeService = recipeService;
    }

    /** {@inheritDoc} */
    @Override
    public RecipePhotoDto addPhoto(UUID recipeUuid, UUID currentUserId, byte[] imageData) {
        List<RecipePhotoDto> updated = recipeService.updatePhotos(recipeUuid, currentUserId, photos -> {
            RecipePhotoPolicy.StrippedPhoto stripped = RecipePhotoPolicy.stripMetadata(imageData);
            RecipePhotoPolicy.validateCanAddPhoto(photos.size());

            int nextOrderId = photos.isEmpty() ? 1 : photos.getLast().orderId() + 1;
            RecipePhotoDto photo =
                    new RecipePhotoDto(UUID.randomUUID(), stripped.imageData(), stripped.imageType(), nextOrderId,
                            LocalDateTime.now(ZoneId.of("UTC")));
            return Stream.concat(photos.stream(), Stream.of(photo)).toList();
        });
        return updated.getLast();
    }

    /** {@inheritDoc} */
    @Override
    public void deletePhoto(UUID recipeUuid, UUID photoUuid, UUID currentUserId) {
        recipeService.updatePhotos(recipeUuid, currentUserId, photos -> {
            List<RecipePhotoDto> remaining =
                    photos.stream().filter(photo -> !photo.uuid().equals(photoUuid)).toList();
            if (remaining.size() == photos.size()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo not found");
            }
            return remaining;
        });
    }
}
