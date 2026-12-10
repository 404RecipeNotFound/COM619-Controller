package org.example.com619.com619controller.service;

import org.example.com619.com619controller.dto.dto.recipe.RecipePhotoDto;

import java.util.UUID;

/** Defines operations for managing recipe photos. */
public interface RecipePhotoServiceInterface {

    /**
     * Adds a photo after the recipe's existing photos. Only the recipe author may add photos.
     * @param recipeUuid unique identifier of the recipe
     * @param currentUserId unique identifier of the requesting user
     * @param imageData bytes of the photo to add
     * @return details of the created photo
     */
    RecipePhotoDto addPhoto(UUID recipeUuid, UUID currentUserId, byte[] imageData);

    /**
     * Deletes a photo from a recipe. Only the recipe author may delete photos.
     * @param recipeUuid unique identifier of the recipe
     * @param photoUuid unique identifier of the photo
     * @param currentUserId unique identifier of the requesting user
     */
    void deletePhoto(UUID recipeUuid, UUID photoUuid, UUID currentUserId);
}
