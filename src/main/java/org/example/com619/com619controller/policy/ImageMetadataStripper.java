package org.example.com619.com619controller.policy;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

/**
 * Removes metadata (EXIF, GPS location, camera details, text chunks, ...) from uploaded images
 * by decoding them to pixels and encoding the pixels again. Nothing from the original file is
 * copied except the image itself.
 *
 * <p>Phones often store photos sideways and record the correct rotation in the EXIF orientation
 * tag. That tag is removed with the rest of the metadata, so the rotation is applied to the
 * pixels first and the photo still displays the right way up.
 */
public final class ImageMetadataStripper {

    /** JPEG quality used when a JPEG is encoded again. */
    static final float JPEG_QUALITY = 0.9f;

    private ImageMetadataStripper() {
    }

    /**
     * Decodes a PNG or JPEG, turned the right way up.
     *
     * @param maxDimension  largest width or height allowed
     * @param shrinkToFit   if {@code true}, larger images are decoded at a reduced size that fits;
     *                      if {@code false}, they are rejected
     * @param invalidMessage message for files that cannot be decoded
     * @throws ResponseStatusException {@code 400 Bad Request} if the file cannot be decoded, or is too
     *                                 large and {@code shrinkToFit} is {@code false}
     */
    static BufferedImage decode(byte[] imageData, int maxDimension, boolean shrinkToFit, String invalidMessage) {
        BufferedImage image = read(imageData, maxDimension, shrinkToFit, invalidMessage);
        if (RecipePhotoPolicy.isJpeg(imageData)) {
            image = applyOrientation(image, JpegExifOrientation.read(imageData));
        }
        return image;
    }

    static byte[] encodePng(BufferedImage image) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            if (!ImageIO.write(image, "png", output)) {
                throw new IllegalStateException("No PNG writer available");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not encode image as PNG", e);
        }
        return output.toByteArray();
    }

    static byte[] encodeJpeg(BufferedImage image) {
        BufferedImage rgb = toRgb(image);
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
        if (!writers.hasNext()) {
            throw new IllegalStateException("No JPEG writer available");
        }
        ImageWriter writer = writers.next();
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (ImageOutputStream stream = ImageIO.createImageOutputStream(output)) {
            writer.setOutput(stream);
            ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(JPEG_QUALITY);
            // No metadata is passed in, so only the standard JFIF header is written.
            writer.write(null, new IIOImage(rgb, null, null), param);
        } catch (IOException e) {
            throw new IllegalStateException("Could not encode image as JPEG", e);
        } finally {
            writer.dispose();
        }
        return output.toByteArray();
    }

    private static BufferedImage read(byte[] imageData, int maxDimension, boolean shrinkToFit, String invalidMessage) {
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(imageData))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw badRequest(invalidMessage);
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                // Check the size from the header before decoding the pixels.
                int largest = Math.max(reader.getWidth(0), reader.getHeight(0));
                ImageReadParam param = reader.getDefaultReadParam();
                if (largest > maxDimension) {
                    if (!shrinkToFit) {
                        throw badRequest("Image must be at most " + maxDimension + "x" + maxDimension + " pixels");
                    }
                    // Decode every n-th pixel, so a large photo never needs more memory than one that fits.
                    int step = (largest + maxDimension - 1) / maxDimension;
                    param.setSourceSubsampling(step, step, 0, 0);
                }
                return reader.read(0, param);
            } finally {
                reader.dispose();
            }
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IOException | RuntimeException e) {
            // Truncated or corrupt files, and JPEG variants ImageIO cannot decode (such as CMYK).
            throw badRequest(invalidMessage);
        }
    }

    /**
     * Turns the pixels the way the EXIF orientation tag (1-8) says. Each case maps a source
     * pixel (x, y) to its place in the turned image; w and h are the source width and height.
     */
    static BufferedImage applyOrientation(BufferedImage image, int orientation) {
        int w = image.getWidth();
        int h = image.getHeight();
        // new AffineTransform(m00, m10, m01, m11, m02, m12): x' = m00*x + m01*y + m02, y' = m10*x + m11*y + m12
        AffineTransform transform = switch (orientation) {
            case 2 -> new AffineTransform(-1.0, 0.0, 0.0, 1.0, w, 0.0);   // mirrored left-right
            case 3 -> new AffineTransform(-1.0, 0.0, 0.0, -1.0, w, h);    // upside down
            case 4 -> new AffineTransform(1.0, 0.0, 0.0, -1.0, 0.0, h);   // mirrored top-bottom
            case 5 -> new AffineTransform(0.0, 1.0, 1.0, 0.0, 0.0, 0.0);  // mirrored along the main diagonal
            case 6 -> new AffineTransform(0.0, 1.0, -1.0, 0.0, h, 0.0);   // needs turning 90 degrees clockwise
            case 7 -> new AffineTransform(0.0, -1.0, -1.0, 0.0, h, w);   // mirrored along the other diagonal
            case 8 -> new AffineTransform(0.0, -1.0, 1.0, 0.0, 0.0, w);   // needs turning 90 degrees anticlockwise
            default -> null;                                     // 1 or missing: already upright
        };
        if (transform == null) {
            return image;
        }
        boolean swapsSides = orientation >= 5;
        BufferedImage source = toRgb(image);
        BufferedImage turned = new BufferedImage(swapsSides ? h : w, swapsSides ? w : h, BufferedImage.TYPE_INT_RGB);
        return new AffineTransformOp(transform, AffineTransformOp.TYPE_NEAREST_NEIGHBOR).filter(source, turned);
    }

    private static BufferedImage toRgb(BufferedImage image) {
        if (image.getType() == BufferedImage.TYPE_INT_RGB) {
            return image;
        }
        BufferedImage rgb = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = rgb.createGraphics();
        try {
            graphics.drawImage(image, 0, 0, null);
        } finally {
            graphics.dispose();
        }
        return rgb;
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
