package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.service.impl.mock.MockProfilePictureService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The deprecated avatar endpoint is the profile picture under another name. */
@SuppressWarnings("removal")
class UserAvatarControllerTest {

    private static final UUID USER_UUID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID USER_WITHOUT_AVATAR_UUID =
            UUID.fromString("55555555-5555-5555-5555-555555555555");
    private static final String AVATAR = "/account/avatar";
    private static final String PROFILE_PICTURE = "/user/me/profile-picture";

    private final MockProfilePictureService service = new MockProfilePictureService();
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new UserAvatarController(service), new ProfilePictureController(service))
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();

    @AfterEach
    void logOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void avatarUploadIsStoredAsTheProfilePictureInPng() throws Exception {
        logIn();

        mvc.perform(upload(encode("jpg"))).andExpect(status().isNoContent());

        byte[] stored = service.getProfilePicture(USER_UUID).orElseThrow();
        assertThat(stored).startsWith(0x89, 'P', 'N', 'G');
        mvc.perform(get(AVATAR))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(header().string("Cache-Control", containsString("no-store")))
                .andExpect(content().bytes(stored));
        mvc.perform(get(PROFILE_PICTURE))
                .andExpect(status().isOk())
                .andExpect(content().bytes(stored));
    }

    @Test
    void profilePictureUploadIsServedAsTheAvatar() throws Exception {
        byte[] png = encode("png");
        logIn();

        mvc.perform(multipart(org.springframework.http.HttpMethod.PUT, PROFILE_PICTURE)
                        .file(new MockMultipartFile("picture", "p.png", "image/png", png)))
                .andExpect(status().isNoContent());

        mvc.perform(get(AVATAR))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(png));
    }

    @Test
    void legacyJpegIsServedWithItsRealContentType() throws Exception {
        // Pictures uploaded through /account/avatar before it was aligned were stored as sent.
        byte[] legacyJpeg = encode("jpg");
        @SuppressWarnings("unchecked")
        java.util.Map<UUID, byte[]> pictures =
                (java.util.Map<UUID, byte[]>) ReflectionTestUtils.getField(service, "pictures");
        pictures.put(USER_UUID, legacyJpeg);
        logIn();

        mvc.perform(get(AVATAR))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG));
        mvc.perform(get(PROFILE_PICTURE))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG));
    }

    @Test
    void noAvatarIsNoContent() throws Exception {
        logIn(USER_WITHOUT_AVATAR_UUID);

        mvc.perform(get(AVATAR))
                .andExpect(status().isNoContent())
                .andExpect(header().string("Cache-Control", containsString("no-store")));
    }

    @Test
    void rejectsMissingEmptyAndUnsupportedFiles() throws Exception {
        logIn();

        mvc.perform(multipart(AVATAR)).andExpect(status().isBadRequest());
        mvc.perform(upload(new byte[0])).andExpect(status().isBadRequest());
        mvc.perform(upload(new byte[]{1, 2, 3})).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsRequestsWithoutAnAuthenticatedUser() throws Exception {
        mvc.perform(get(AVATAR)).andExpect(status().isUnauthorized());
        mvc.perform(upload(encode("jpg"))).andExpect(status().isUnauthorized());
    }

    private static MockMultipartHttpServletRequestBuilder upload(byte[] data) {
        return multipart(AVATAR).file(new MockMultipartFile("avatar", "avatar.jpg", "image/jpeg", data));
    }

    private static byte[] encode(String format) throws IOException {
        BufferedImage image = new BufferedImage(3, 2, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, format, out);
        return out.toByteArray();
    }

    private void logIn() {
        logIn(USER_UUID);
    }

    private void logIn(UUID userUuid) {
        Users user = new Users();
        ReflectionTestUtils.setField(user, "uuid", userUuid);
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }
}
