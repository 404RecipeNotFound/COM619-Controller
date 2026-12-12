package org.example.com619.com619controller.policy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.image.BufferedImage;

import static org.assertj.core.api.Assertions.assertThat;

class ImageMetadataStripperTest {

    @Test
    void testImagesReallyCarryTheMetadata() {
        // Guards the other tests: the secret must be in the input for its absence to mean anything.
        assertThat(TestImages.contains(TestImages.withExif(TestImages.jpeg(4, 3), 1), TestImages.SECRET)).isTrue();
        assertThat(TestImages.contains(TestImages.withPngMetadata(TestImages.png(4, 3)), TestImages.SECRET)).isTrue();
        assertThat(JpegExifOrientation.read(TestImages.withExif(TestImages.jpeg(4, 3), 6))).isEqualTo(6);
    }

    @Test
    void jpegWithoutExifIsUpright() {
        assertThat(JpegExifOrientation.read(TestImages.jpeg(4, 3))).isEqualTo(JpegExifOrientation.UPRIGHT);
    }

    @Test
    void truncatedExifIsTreatedAsUpright() {
        byte[] jpeg = TestImages.withExif(TestImages.jpeg(4, 3), 6);
        byte[] truncated = java.util.Arrays.copyOf(jpeg, 20);

        assertThat(JpegExifOrientation.read(truncated)).isEqualTo(JpegExifOrientation.UPRIGHT);
    }

    @Test
    void invalidOrientationValueIsTreatedAsUpright() {
        assertThat(JpegExifOrientation.read(TestImages.withExif(TestImages.jpeg(4, 3), 99)))
                .isEqualTo(JpegExifOrientation.UPRIGHT);
    }

    @Test
    void orientationSixIsTurnedClockwise() {
        // Stored sideways: red on the left, blue on the right. Turned 90 degrees clockwise, red is on top.
        byte[] jpeg = TestImages.withExif(TestImages.redLeftBlueRightJpeg(40, 20), 6);

        BufferedImage image = ImageMetadataStripper.decode(jpeg, 4096, false, "invalid");

        assertThat(image.getWidth()).isEqualTo(20);
        assertThat(image.getHeight()).isEqualTo(40);
        assertReddish(image.getRGB(10, 5));
        assertBluish(image.getRGB(10, 35));
    }

    @Test
    void orientationEightIsTurnedAnticlockwise() {
        byte[] jpeg = TestImages.withExif(TestImages.redLeftBlueRightJpeg(40, 20), 8);

        BufferedImage image = ImageMetadataStripper.decode(jpeg, 4096, false, "invalid");

        assertThat(image.getWidth()).isEqualTo(20);
        assertThat(image.getHeight()).isEqualTo(40);
        assertBluish(image.getRGB(10, 5));
        assertReddish(image.getRGB(10, 35));
    }

    @Test
    void orientationThreeIsTurnedUpsideDown() {
        byte[] jpeg = TestImages.withExif(TestImages.redLeftBlueRightJpeg(40, 20), 3);

        BufferedImage image = ImageMetadataStripper.decode(jpeg, 4096, false, "invalid");

        assertThat(image.getWidth()).isEqualTo(40);
        assertBluish(image.getRGB(5, 10));
        assertReddish(image.getRGB(35, 10));
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4, 5, 7})
    void mirroredOrientationsKeepTheRightSize(int orientation) {
        byte[] jpeg = TestImages.withExif(TestImages.redLeftBlueRightJpeg(40, 20), orientation);

        BufferedImage image = ImageMetadataStripper.decode(jpeg, 4096, false, "invalid");

        boolean swapsSides = orientation >= 5;
        assertThat(image.getWidth()).isEqualTo(swapsSides ? 20 : 40);
        assertThat(image.getHeight()).isEqualTo(swapsSides ? 40 : 20);
    }

    private static void assertReddish(int rgb) {
        assertThat((rgb >> 16) & 0xFF).as("red").isGreaterThan(200);
        assertThat(rgb & 0xFF).as("blue").isLessThan(60);
    }

    private static void assertBluish(int rgb) {
        assertThat((rgb >> 16) & 0xFF).as("red").isLessThan(60);
        assertThat(rgb & 0xFF).as("blue").isGreaterThan(200);
    }
}
