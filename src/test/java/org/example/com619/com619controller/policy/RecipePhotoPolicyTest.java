package org.example.com619.com619controller.policy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class RecipePhotoPolicyTest {

    @Test
    void acceptsJpegPngAndWebp() {
        byte[] jpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 1};
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1};
        byte[] webp = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P', 1};

        assertThatCode(() -> RecipePhotoPolicy.validateImage(jpeg)).doesNotThrowAnyException();
        assertThatCode(() -> RecipePhotoPolicy.validateImage(png)).doesNotThrowAnyException();
        assertThatCode(() -> RecipePhotoPolicy.validateImage(webp)).doesNotThrowAnyException();
        assertThat(RecipePhotoPolicy.validateImage(jpeg)).isEqualTo("image/jpeg");
        assertThat(RecipePhotoPolicy.validateImage(png)).isEqualTo("image/png");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "x", "GIF89a", "<svg></svg>"})
    void rejectsOtherFiles(String content) {
        byte[] file = content.getBytes(StandardCharsets.UTF_8);

        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> RecipePhotoPolicy.validateImage(file))
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void removesExifFromJpegAndKeepsItAJpeg() {
        RecipePhotoPolicy.StrippedPhoto result =
                RecipePhotoPolicy.stripMetadata(TestImages.withExif(TestImages.jpeg(8, 6), 1));

        assertThat(result.imageType()).isEqualTo(RecipePhotoPolicy.JPEG_TYPE);
        assertThat(RecipePhotoPolicy.isJpeg(result.imageData())).isTrue();
        assertThat(TestImages.contains(result.imageData(), TestImages.SECRET)).isFalse();
        assertThat(TestImages.contains(result.imageData(), "Exif")).isFalse();
    }

    @Test
    void turnsSidewaysJpegUpright() throws IOException {
        byte[] stored = RecipePhotoPolicy.stripMetadata(TestImages.withExif(TestImages.jpeg(8, 6), 6)).imageData();

        BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(stored));
        assertThat(decoded.getWidth()).isEqualTo(6);
        assertThat(decoded.getHeight()).isEqualTo(8);
    }

    @Test
    void removesMetadataFromPngAndKeepsItAPng() {
        RecipePhotoPolicy.StrippedPhoto result =
                RecipePhotoPolicy.stripMetadata(TestImages.withPngMetadata(TestImages.png(8, 6)));

        assertThat(result.imageType()).isEqualTo(RecipePhotoPolicy.PNG_TYPE);
        assertThat(RecipePhotoPolicy.isPng(result.imageData())).isTrue();
        assertThat(TestImages.contains(result.imageData(), TestImages.SECRET)).isFalse();
        assertThat(TestImages.contains(result.imageData(), "tEXt")).isFalse();
        assertThat(TestImages.contains(result.imageData(), "eXIf")).isFalse();
    }

    @Test
    void shrinksPhotosLargerThanTheLimit() throws IOException {
        byte[] stored = RecipePhotoPolicy.stripMetadata(
                TestImages.png(RecipePhotoPolicy.MAX_DIMENSION * 2 + 10, 4)).imageData();

        BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(stored));
        assertThat(decoded.getWidth()).isLessThanOrEqualTo(RecipePhotoPolicy.MAX_DIMENSION);
    }

    @Test
    void rejectsCorruptJpeg() {
        byte[] corrupt = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 1};

        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> RecipePhotoPolicy.stripMetadata(corrupt))
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void allowsTenPhotos() {
        assertThatCode(() -> RecipePhotoPolicy.validateCanAddPhoto(9)).doesNotThrowAnyException();
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> RecipePhotoPolicy.validateCanAddPhoto(10))
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
    }
}
