package org.example.com619.com619controller.service.impl.live;

import jakarta.persistence.EntityManager;
import org.example.com619.com619controller.entity.Users;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Runs against the real database. Every test is rolled back.
 */
@SpringBootTest
@Transactional
class ProfilePictureServiceTest {

    @Autowired
    private ProfilePictureService service;
    @Autowired
    private EntityManager entityManager;

    private UUID user;

    @BeforeEach
    void setUp() {
        Users entity = new Users();
        entity.setEmail(UUID.randomUUID() + "@example.com");
        entity.setPassword("not-a-real-hash");
        entityManager.persist(entity);
        user = entity.getUuid();
    }

    @Test
    void userWithoutPictureHasNone() {
        assertThat(service.getProfilePicture(user)).isEmpty();
    }

    @Test
    void storesPngAndReplacesIt() throws IOException {
        byte[] first = encode(4, 3, "png");
        byte[] second = encode(5, 5, "png");

        service.setProfilePicture(user, first);
        assertThat(width(service.getProfilePicture(user).orElseThrow())).isEqualTo(4);

        service.setProfilePicture(user, second);
        assertThat(width(service.getProfilePicture(user).orElseThrow())).isEqualTo(5);
    }

    @Test
    void storesJpegAsPng() throws IOException {
        service.setProfilePicture(user, encode(4, 3, "jpg"));

        assertThat(service.getProfilePicture(user).orElseThrow()).startsWith(0x89, 'P', 'N', 'G');
    }

    @Test
    void deletesPicture() throws IOException {
        service.setProfilePicture(user, encode(4, 3, "png"));

        service.deleteProfilePicture(user);
        service.deleteProfilePicture(user);

        assertThat(service.getProfilePicture(user)).isEmpty();
    }

    @Test
    void unknownUserIsNotFound() {
        UUID unknown = UUID.randomUUID();

        assertNotFound(() -> service.getProfilePicture(unknown));
        assertNotFound(() -> service.setProfilePicture(unknown, encode(4, 3, "png")));
        assertNotFound(() -> service.deleteProfilePicture(unknown));
    }

    private static void assertNotFound(org.assertj.core.api.ThrowableAssert.ThrowingCallable call) {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(call)
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    private static byte[] encode(int width, int height, String format) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), format, output);
        return output.toByteArray();
    }

    private static int width(byte[] png) throws IOException {
        return ImageIO.read(new java.io.ByteArrayInputStream(png)).getWidth();
    }
}
