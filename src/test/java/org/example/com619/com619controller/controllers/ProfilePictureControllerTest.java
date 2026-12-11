package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.service.impl.mock.MockProfilePictureService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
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
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProfilePictureControllerTest {

    private static final UUID USER = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final String OWN = "/user/me/profile-picture";

    private final MockProfilePictureService service = new MockProfilePictureService();
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new ProfilePictureController(service))
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();

    @AfterEach
    void logOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void uploadsPngAndServesItBack() throws Exception {
        byte[] png = encode("png");
        logIn();

        mvc.perform(upload(png)).andExpect(status().isNoContent());

        mvc.perform(get(OWN))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(header().string("Cache-Control", "no-cache"))
                .andExpect(content().bytes(png));
        mvc.perform(get("/user/" + USER + "/profile-picture"))
                .andExpect(status().isOk())
                .andExpect(content().bytes(png));
    }

    @Test
    void convertsJpegToPng() throws Exception {
        logIn();

        mvc.perform(upload(encode("jpg"))).andExpect(status().isNoContent());

        byte[] stored = service.getProfilePicture(USER).orElseThrow();
        assertThat(stored).startsWith(0x89, 'P', 'N', 'G');
    }

    @Test
    void rejectsWebpAndOtherFiles() throws Exception {
        logIn();

        mvc.perform(upload("RIFF\0\0\0\0WEBPVP8 ".getBytes(StandardCharsets.ISO_8859_1)))
                .andExpect(status().isBadRequest());
        mvc.perform(upload("GIF89a".getBytes(StandardCharsets.UTF_8))).andExpect(status().isBadRequest());
        assertThat(service.getProfilePicture(USER)).isEmpty();
    }

    @Test
    void missingOrEmptyFileIsBadRequest() throws Exception {
        logIn();

        mvc.perform(multipart(HttpMethod.PUT, OWN)).andExpect(status().isBadRequest());
        mvc.perform(upload(new byte[0])).andExpect(status().isBadRequest());
    }

    @Test
    void deletesPicture() throws Exception {
        service.setProfilePicture(USER, encode("png"));
        logIn();

        mvc.perform(delete(OWN)).andExpect(status().isNoContent());
        mvc.perform(get(OWN)).andExpect(status().isNotFound());
        // Deleting again is fine.
        mvc.perform(delete(OWN)).andExpect(status().isNoContent());
    }

    @Test
    void missingPictureIsNotFound() throws Exception {
        mvc.perform(get("/user/" + UUID.randomUUID() + "/profile-picture")).andExpect(status().isNotFound());
    }

    @Test
    void rejectsRequestsWithoutUser() throws Exception {
        mvc.perform(upload(encode("png"))).andExpect(status().isUnauthorized());
        mvc.perform(get(OWN)).andExpect(status().isUnauthorized());
        mvc.perform(delete(OWN)).andExpect(status().isUnauthorized());
    }

    private static MockMultipartHttpServletRequestBuilder upload(byte[] file) {
        return (MockMultipartHttpServletRequestBuilder) multipart(HttpMethod.PUT, OWN)
                .file(new MockMultipartFile("picture", file));
    }

    private static byte[] encode(String format) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(4, 3, BufferedImage.TYPE_INT_RGB), format, output);
        return output.toByteArray();
    }

    private void logIn() {
        Users user = new Users();
        user.setId(1L);
        ReflectionTestUtils.setField(user, "uuid", USER);
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }
}
