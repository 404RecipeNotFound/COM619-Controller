package org.example.com619.com619controller.service;

import org.example.com619.com619controller.dto.dto.recipe.RecipePhotoDto;

import java.util.UUID;

public interface RecipePhotoServiceInterface {

    /**
     * Adds a photo after the recipe's existing photos. Only the recipe author may add photos.
     */
    RecipePhotoDto addPhoto(UUID recipeUuid, UUID currentUserId, byte[] imageData);

    /**
     * Deletes a photo from a recipe. Only the recipe author may delete photos.
     */
    void deletePhoto(UUID recipeUuid, UUID photoUuid, UUID currentUserId);
}
