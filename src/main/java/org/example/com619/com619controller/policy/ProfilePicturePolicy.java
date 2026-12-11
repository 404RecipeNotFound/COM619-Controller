package org.example.com619.com619controller.policy;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

/**
 * Profile pictures are always stored as PNG. PNG uploads are kept as they are and JPEG uploads
 * are converted to PNG; anything else (WebP, GIF, SVG, ...) is rejected.
 */
public final class ProfilePicturePolicy {

    /** Largest width or height accepted, so a small file cannot decode into a huge image. */
    public static final int MAX_DIMENSION = 4096;

    private static final String INVALID_MESSAGE = "Profile picture must be a PNG or JPEG image";

    private ProfilePicturePolicy() {
    }

    /**
     * Checks the file's contents (not its name or content type, which the client chooses) and
     * returns PNG bytes ready to store.
     *
     * @return the upload unchanged if it is a PNG, or the upload converted to PNG if it is a JPEG
     * @throws ResponseStatusException {@code 400 Bad Request} if the file is not a readable PNG or JPEG,
     *                                 or is wider or taller than {@value #MAX_DIMENSION} pixels
     */
    public static byte[] toPng(byte[] imageData) {
        boolean png = RecipePhotoPolicy.isPng(imageData);
        if (!png && !RecipePhotoPolicy.isJpeg(imageData)) {
            throw badRequest(INVALID_MESSAGE);
        }

        BufferedImage image = read(imageData);
        if (png) {
            return imageData;
        }
        return writePng(image);
    }

    private static BufferedImage read(byte[] imageData) {
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(imageData))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw badRequest(INVALID_MESSAGE);
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                // Check the size from the header before decoding the pixels.
                if (reader.getWidth(0) > MAX_DIMENSION || reader.getHeight(0) > MAX_DIMENSION) {
                    throw badRequest("Profile picture must be at most "
                            + MAX_DIMENSION + "x" + MAX_DIMENSION + " pixels");
                }
                return reader.read(0);
            } finally {
                reader.dispose();
            }
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IOException | RuntimeException e) {
            // Truncated or corrupt files, and JPEG variants ImageIO cannot decode (such as CMYK).
            throw badRequest(INVALID_MESSAGE);
        }
    }

    private static byte[] writePng(BufferedImage image) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            if (!ImageIO.write(image, "png", output)) {
                throw new IllegalStateException("No PNG writer available");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not convert profile picture to PNG", e);
        }
        return output.toByteArray();
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
