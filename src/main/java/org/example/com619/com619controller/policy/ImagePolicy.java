package org.example.com619.com619controller.policy;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Optional;

/**
 * Validates image bytes and identifies their media type for image endpoints.
 */
public final class ImagePolicy {

    private static final byte[] JPEG_SIGNATURE = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final byte[] WEBP_RIFF_SIGNATURE = {'R', 'I', 'F', 'F'};
    private static final byte[] WEBP_SIGNATURE = {'W', 'E', 'B', 'P'};

    private ImagePolicy() {
    }

    /**
     * Validates the image bytes and returns their media type.
     *
     * @throws ResponseStatusException {@code 400 Bad Request} if the bytes are not JPEG, PNG, or WebP
     */
    public static MediaType validateImage(byte[] imageData) {
        return detectMediaType(imageData).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image must be a JPEG, PNG, or WebP image"));
    }

    /**
     * Identifies an image format from its signature rather than client-supplied metadata.
     */
    public static Optional<MediaType> detectMediaType(byte[] imageData) {
        if (startsWith(imageData, JPEG_SIGNATURE)) {
            return Optional.of(MediaType.IMAGE_JPEG);
        }
        if (startsWith(imageData, PNG_SIGNATURE)) {
            return Optional.of(MediaType.IMAGE_PNG);
        }
        if (startsWith(imageData, WEBP_RIFF_SIGNATURE)
                && hasSignatureAt(imageData, 8, WEBP_SIGNATURE)) {
            return Optional.of(MediaType.parseMediaType("image/webp"));
        }
        return Optional.empty();
    }

    private static boolean startsWith(byte[] data, byte[] signature) {
        return hasSignatureAt(data, 0, signature);
    }

    private static boolean hasSignatureAt(byte[] data, int offset, byte[] signature) {
        return data != null
                && data.length >= offset + signature.length
                && Arrays.equals(data, offset, offset + signature.length, signature, 0, signature.length);
    }
}
