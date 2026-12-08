package org.example.com619.com619controller.policy;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Photo rules shared by the mock and live services so both behave the same way.
 * The maximum file size is set by {@code spring.servlet.multipart.max-file-size}.
 */
public final class RecipePhotoPolicy {

    public static final int MAX_PHOTOS_PER_RECIPE = 10;

    private RecipePhotoPolicy() {
    }

    /**
     * Checks the file's contents, because its name and content type are chosen by the client.
     *
     * @throws ResponseStatusException {@code 400 Bad Request} if the file is not a JPEG, PNG, or WebP
     */
    public static void validateImage(byte[] imageData) {
        ImagePolicy.validateImage(imageData);
    }

    /**
     * @throws ResponseStatusException {@code 409 Conflict} if the recipe has no room for another photo
     */
    public static void validateCanAddPhoto(long currentPhotoCount) {
        if (currentPhotoCount >= MAX_PHOTOS_PER_RECIPE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A recipe can have at most " + MAX_PHOTOS_PER_RECIPE + " photos");
        }
    }
}
