package org.example.com619.com619controller.policy;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Profile pictures are always stored as PNG. PNG and JPEG uploads are decoded and encoded again
 * as a new PNG, which removes all their metadata (EXIF, location, text chunks, ...); anything
 * else (WebP, GIF, SVG, ...) is rejected.
 */
public final class ProfilePicturePolicy {

    /** Largest width or height accepted, so a small file cannot decode into a huge image. */
    public static final int MAX_DIMENSION = 4096;

    private static final String INVALID_MESSAGE = "Profile picture must be a PNG or JPEG image";

    private ProfilePicturePolicy() {
    }

    /**
     * Checks the file's contents (not its name or content type, which the client chooses) and
     * returns PNG bytes, without metadata, ready to store.
     *
     * @return a new PNG of the upload's pixels, turned the right way up for JPEGs with an EXIF orientation
     * @throws ResponseStatusException {@code 400 Bad Request} if the file is not a readable PNG or JPEG,
     *                                 or is wider or taller than {@value #MAX_DIMENSION} pixels
     */
    public static byte[] toPng(byte[] imageData) {
        if (!RecipePhotoPolicy.isPng(imageData) && !RecipePhotoPolicy.isJpeg(imageData)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_MESSAGE);
        }
        return ImageMetadataStripper.encodePng(
                ImageMetadataStripper.decode(imageData, MAX_DIMENSION, false, INVALID_MESSAGE));
    }
}
