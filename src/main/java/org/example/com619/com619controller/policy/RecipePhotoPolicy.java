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

    /** Photos wider or taller than this are shrunk to fit, which also bounds the memory a decode needs. */
    public static final int MAX_DIMENSION = 4096;

    private static final String INVALID_MESSAGE = "Photo must be a JPEG or PNG image";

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
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_MESSAGE);
    }

    /**
     * Checks the file's contents and returns a copy of the photo with all its metadata (EXIF,
     * location, camera details, text chunks, ...) removed, in the same format as the upload.
     * JPEGs are turned the right way up using their EXIF orientation first. Photos wider or
     * taller than {@value #MAX_DIMENSION} pixels are shrunk to fit.
     *
     * @throws ResponseStatusException {@code 400 Bad Request} if the file is not a readable JPEG or PNG
     */
    public static StrippedPhoto stripMetadata(byte[] imageData) {
        String imageType = validateImage(imageData);
        var image = ImageMetadataStripper.decode(imageData, MAX_DIMENSION, true, INVALID_MESSAGE);
        byte[] stripped = JPEG_TYPE.equals(imageType)
                ? ImageMetadataStripper.encodeJpeg(image)
                : ImageMetadataStripper.encodePng(image);
        return new StrippedPhoto(stripped, imageType);
    }

    /** A photo ready to store: its bytes without metadata, and their MIME type. */
    public record StrippedPhoto(byte[] imageData, String imageType) {
        @Override
        public boolean equals(Object other) {
            return this == other || other instanceof StrippedPhoto(byte[] imageData, String imageType)
                    && Arrays.equals(imageData, StrippedPhoto.this.imageData)
                    && java.util.Objects.equals(imageType, StrippedPhoto.this.imageType);
        }

        @Override
        public int hashCode() {
            return 31 * Arrays.hashCode(imageData) + java.util.Objects.hashCode(imageType);
        }

        @Override
        public String toString() {
            return "StrippedPhoto[imageData=" + Arrays.toString(imageData)
                    + ", imageType=" + imageType + "]";
        }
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
