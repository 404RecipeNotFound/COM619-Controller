package org.example.com619.com619controller.policy;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;

/**
 * Photo rules shared by the mock and live services so both behave the same way.
 * The maximum file size is set by {@code spring.servlet.multipart.max-file-size}.
 */
public final class RecipePhotoPolicy {

    public static final int MAX_PHOTOS_PER_RECIPE = 10;

    // The bytes every JPEG and PNG file starts with.
    private static final byte[] JPEG_SIGNATURE = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};

    private RecipePhotoPolicy() {
    }

    /**
     * Checks the file's contents, because its name and content type are chosen by the client.
     *
     * @throws ResponseStatusException {@code 400 Bad Request} if the file is not a JPEG or PNG
     */
    public static void validateImage(byte[] imageData) {
        if (!startsWith(imageData, JPEG_SIGNATURE) && !startsWith(imageData, PNG_SIGNATURE)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Photo must be a JPEG or PNG image");
        }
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

    private static boolean startsWith(byte[] data, byte[] signature) {
        return data.length >= signature.length
                && Arrays.equals(data, 0, signature.length, signature, 0, signature.length);
    }
}
