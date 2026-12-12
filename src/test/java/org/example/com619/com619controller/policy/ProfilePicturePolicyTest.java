package org.example.com619.com619controller.policy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ProfilePicturePolicyTest {

    @Test
    void reencodesPng() throws IOException {
        byte[] png = encode(image(4, 3), "png");

        byte[] result = ProfilePicturePolicy.toPng(png);

        assertThat(result).isNotSameAs(png);
        assertThat(RecipePhotoPolicy.isPng(result)).isTrue();
        BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(result));
        assertThat(decoded.getWidth()).isEqualTo(4);
        assertThat(decoded.getHeight()).isEqualTo(3);
    }

    @Test
    void removesMetadataFromPng() {
        byte[] result = ProfilePicturePolicy.toPng(TestImages.withPngMetadata(TestImages.png(4, 3)));

        assertThat(TestImages.contains(result, TestImages.SECRET)).isFalse();
        assertThat(TestImages.contains(result, "tEXt")).isFalse();
        assertThat(TestImages.contains(result, "eXIf")).isFalse();
    }

    @Test
    void removesExifFromJpegAndTurnsItUpright() throws IOException {
        byte[] result = ProfilePicturePolicy.toPng(TestImages.withExif(TestImages.jpeg(4, 2), 6));

        assertThat(TestImages.contains(result, TestImages.SECRET)).isFalse();
        assertThat(TestImages.contains(result, "Exif")).isFalse();
        BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(result));
        assertThat(decoded.getWidth()).isEqualTo(2);
        assertThat(decoded.getHeight()).isEqualTo(4);
    }

    @Test
    void convertsJpegToPng() throws IOException {
        byte[] jpeg = encode(image(4, 3), "jpg");

        byte[] result = ProfilePicturePolicy.toPng(jpeg);

        assertThat(RecipePhotoPolicy.isPng(result)).isTrue();
        BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(result));
        assertThat(decoded.getWidth()).isEqualTo(4);
        assertThat(decoded.getHeight()).isEqualTo(3);
    }

    @Test
    void rejectsWebp() {
        // RIFF....WEBPVP8 header
        byte[] webp = "RIFF\0\0\0\0WEBPVP8 ".getBytes(StandardCharsets.ISO_8859_1);

        assertBadRequest(webp);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "x", "GIF89a", "<svg></svg>"})
    void rejectsOtherFiles(String content) {
        assertBadRequest(content.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void rejectsCorruptPngAndJpeg() throws IOException {
        byte[] png = encode(image(4, 3), "png");
        byte[] jpeg = encode(image(4, 3), "jpg");

        assertBadRequest(Arrays.copyOf(png, 12));
        assertBadRequest(Arrays.copyOf(jpeg, 4));
    }

    @Test
    void rejectsImagesLargerThanTheLimit() throws IOException {
        byte[] tooWide = encode(image(ProfilePicturePolicy.MAX_DIMENSION + 1, 1), "png");

        assertBadRequest(tooWide);
    }

    @Test
    void rejectsImagesTallerThanTheLimit() throws IOException {
        byte[] tooTall = encode(image(1, ProfilePicturePolicy.MAX_DIMENSION + 1), "png");

        assertBadRequest(tooTall);
    }

    @Test
    void acceptsImagesExactlyAtTheLimit() throws IOException {
        byte[] atLimit = encode(image(ProfilePicturePolicy.MAX_DIMENSION, 1), "png");

        BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(ProfilePicturePolicy.toPng(atLimit)));
        assertThat(decoded.getWidth()).isEqualTo(ProfilePicturePolicy.MAX_DIMENSION);
    }

    private static void assertBadRequest(byte[] file) {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> ProfilePicturePolicy.toPng(file))
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    private static BufferedImage image(int width, int height) {
        return new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    }

    private static byte[] encode(BufferedImage image, String format) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, format, output);
        return output.toByteArray();
    }
}
