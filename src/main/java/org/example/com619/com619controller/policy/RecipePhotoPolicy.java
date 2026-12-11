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

    public static final String JPEG_TYPE = "image/jpeg";
    public static final String PNG_TYPE = "image/png";

    // The bytes every JPEG and PNG file starts with.
    private static final byte[] JPEG_SIGNATURE = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};

    private RecipePhotoPolicy() {
    }

    /**
     * Checks the file's contents, because its name and content type are chosen by the client.
     *
     * @return the image's MIME type, {@value #JPEG_TYPE} or {@value #PNG_TYPE}
     * @throws ResponseStatusException {@code 400 Bad Request} if the file is not a JPEG or PNG
     */
    public static String validateImage(byte[] imageData) {
        if (isJpeg(imageData)) {
            return JPEG_TYPE;
        }
        if (isPng(imageData)) {
            return PNG_TYPE;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Photo must be a JPEG or PNG image");
    }

    public static boolean isJpeg(byte[] data) {
        return startsWith(data, JPEG_SIGNATURE);
    }

    public static boolean isPng(byte[] data) {
        return startsWith(data, PNG_SIGNATURE);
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
