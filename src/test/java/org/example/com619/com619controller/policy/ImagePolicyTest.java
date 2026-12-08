package org.example.com619.com619controller.policy;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ImagePolicyTest {

    @Test
    void identifiesJpegPngAndWebpMediaTypesFromImageSignatures() {
        assertThat(ImagePolicy.validateImage(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1}))
                .isEqualTo(MediaType.IMAGE_JPEG);
        assertThat(ImagePolicy.validateImage(new byte[]{
                (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1
        })).isEqualTo(MediaType.IMAGE_PNG);
        assertThat(ImagePolicy.validateImage(new byte[]{
                'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P', 1
        })).isEqualTo(MediaType.parseMediaType("image/webp"));
    }

    @Test
    void rejectsUnsupportedOrIncompleteImageSignatures() {
        assertThat(ImagePolicy.detectMediaType(new byte[]{'R', 'I', 'F', 'F', 0, 0, 0, 0, 'X', 'X', 'X', 'X'}))
                .isEqualTo(Optional.empty());
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> ImagePolicy.validateImage(new byte[0]));
    }
}
