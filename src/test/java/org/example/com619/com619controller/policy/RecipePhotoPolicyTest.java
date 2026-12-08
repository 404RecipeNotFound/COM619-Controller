package org.example.com619.com619controller.policy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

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
    void allowsTenPhotos() {
        assertThatCode(() -> RecipePhotoPolicy.validateCanAddPhoto(9)).doesNotThrowAnyException();
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> RecipePhotoPolicy.validateCanAddPhoto(10))
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
    }
}
