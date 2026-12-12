package org.example.com619.com619controller.policy;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;

/**
 * Real JPEG and PNG files for tests, optionally carrying metadata that uploads must lose.
 */
public final class TestImages {

    /** Text placed inside test metadata; it must never appear in a stored image. */
    public static final String SECRET = "SECRET-GPS-51.5072N-0.1276W";

    private TestImages() {
    }

    public static byte[] jpeg(int width, int height) {
        return encode(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), "jpg");
    }

    public static byte[] png(int width, int height) {
        return encode(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), "png");
    }

    /** A JPEG with the left half red and the right half blue. */
    public static byte[] redLeftBlueRightJpeg(int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(Color.RED);
        graphics.fillRect(0, 0, width / 2, height);
        graphics.setColor(Color.BLUE);
        graphics.fillRect(width / 2, 0, width - width / 2, height);
        graphics.dispose();
        return encode(image, "jpg");
    }

    /**
     * Adds an EXIF block, as a phone camera would, holding the given orientation and {@link #SECRET}.
     */
    public static byte[] withExif(byte[] jpeg, int orientation) {
        byte[] secret = SECRET.getBytes(StandardCharsets.US_ASCII);
        ByteBuffer tiff = ByteBuffer.allocate(8 + 2 + 12 + 4 + secret.length); // big-endian by default
        tiff.put((byte) 'M').put((byte) 'M').putShort((short) 42).putInt(8); // header, IFD0 at offset 8
        tiff.putShort((short) 1);                                              // one entry
        tiff.putShort((short) 0x0112).putShort((short) 3).putInt(1)            // orientation, SHORT, count 1
                .putShort((short) orientation).putShort((short) 0);
        tiff.putInt(0);                                                        // no next IFD
        tiff.put(secret);

        byte[] exifHeader = {'E', 'x', 'i', 'f', 0, 0};
        int segmentLength = 2 + exifHeader.length + tiff.capacity();
        ByteBuffer result = ByteBuffer.allocate(jpeg.length + 2 + segmentLength);
        result.put(jpeg, 0, 2);                                                // start-of-image marker
        result.put((byte) 0xFF).put((byte) 0xE1).putShort((short) segmentLength);
        result.put(exifHeader).put(tiff.array());
        result.put(jpeg, 2, jpeg.length - 2);
        return result.array();
    }

    /** Adds a {@code tEXt} chunk and an {@code eXIf} chunk, both holding {@link #SECRET}. */
    public static byte[] withPngMetadata(byte[] png) {
        byte[] text = chunk("tEXt", ("Comment\0" + SECRET).getBytes(StandardCharsets.ISO_8859_1));
        byte[] exif = chunk("eXIf", ("MM\0*" + SECRET).getBytes(StandardCharsets.ISO_8859_1));
        int afterHeader = 8 + 4 + 4 + 13 + 4; // signature, then the IHDR chunk
        ByteBuffer result = ByteBuffer.allocate(png.length + text.length + exif.length);
        result.put(png, 0, afterHeader).put(text).put(exif).put(png, afterHeader, png.length - afterHeader);
        return result.array();
    }

    public static boolean contains(byte[] file, String text) {
        return new String(file, StandardCharsets.ISO_8859_1).contains(text);
    }

    private static byte[] chunk(String type, byte[] data) {
        byte[] typeBytes = type.getBytes(StandardCharsets.US_ASCII);
        CRC32 crc = new CRC32();
        crc.update(typeBytes);
        crc.update(data);
        return ByteBuffer.allocate(12 + data.length)
                .putInt(data.length).put(typeBytes).put(data).putInt((int) crc.getValue())
                .array();
    }

    private static byte[] encode(BufferedImage image, String format) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, format, output);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return output.toByteArray();
    }
}
