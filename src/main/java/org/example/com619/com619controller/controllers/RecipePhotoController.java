package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.dto.dto.recipe.RecipePhotoDto;
import org.example.com619.com619controller.service.RecipePhotoServiceInterface;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.UUID;

// The current user is read with expression = "uuid" because Users.id is the internal Long id.
/** Handles authenticated photo uploads and deletions for recipes. */
@RestController
@RequestMapping("/recipe/{recipeUuid}/photos")
@PreAuthorize("isAuthenticated()")
public class RecipePhotoController {

    /** Service that validates and manages recipe photos. */
    private final RecipePhotoServiceInterface recipePhotoService;

    /**
     * Creates the controller with its recipe photo service.
     *
     * @param recipePhotoService service for recipe photo operations
     */
    public RecipePhotoController(RecipePhotoServiceInterface recipePhotoService) {
        this.recipePhotoService = recipePhotoService;
    }

    /**
     * Uploads one photo and adds it after the recipe's existing photos.
     *
     * @param recipeUuid    the UUID of the recipe receiving the photo
     * @param photo         the JPEG or PNG file
     * @param currentUserId the authenticated user's UUID (must match the recipe author)
     * @return the created {@link RecipePhotoDto}
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public RecipePhotoDto addPhoto(
            @PathVariable UUID recipeUuid,
            @RequestPart("photo") MultipartFile photo,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) throws IOException {
        requireAuthenticated(currentUserId);
        if (photo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Photo file is required");
        }
        return recipePhotoService.addPhoto(recipeUuid, currentUserId, photo.getBytes());
    }

    /**
     * Deletes a photo from a recipe.
     *
     * @param recipeUuid    the UUID of the recipe the photo belongs to
     * @param photoUuid     the UUID of the photo to delete
     * @param currentUserId the authenticated user's UUID (must match the recipe author)
     */
    @DeleteMapping("/{photoUuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePhoto(
            @PathVariable UUID recipeUuid,
            @PathVariable UUID photoUuid,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        recipePhotoService.deletePhoto(recipeUuid, photoUuid, currentUserId);
    }

    /**
     * Rejects a request when the authenticated user's UUID is unavailable.
     *
     * @param currentUserId UUID resolved from the authenticated principal
     * @throws ResponseStatusException with {@code 401 Unauthorized} if the UUID is {@code null}
     */
    private void requireAuthenticated(UUID currentUserId) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}
