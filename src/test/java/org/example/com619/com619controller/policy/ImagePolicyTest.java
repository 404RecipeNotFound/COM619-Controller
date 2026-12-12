package org.example.com619.com619controller.policy;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ImagePolicyTest {

    @Test
    void identifiesJpegAndPngMediaTypesFromImageSignatures() {
        assertThat(ImagePolicy.validateImage(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1}))
                .isEqualTo(MediaType.IMAGE_JPEG);
        assertThat(ImagePolicy.validateImage(new byte[]{
                (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1
        })).isEqualTo(MediaType.IMAGE_PNG);
    }

    @Test
    void rejectsUnsupportedOrIncompleteImageSignatures() {
        assertThat(ImagePolicy.detectMediaType(new byte[]{'R', 'I', 'F', 'F', 0, 0, 0, 0, 'X', 'X', 'X', 'X'}))
                .isEmpty();
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> ImagePolicy.validateImage(new byte[0]));
    }
}
