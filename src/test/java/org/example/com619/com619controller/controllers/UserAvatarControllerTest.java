package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.service.impl.mock.MockUserAvatarService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserAvatarControllerTest {

    private static final UUID USER_UUID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID USER_WITHOUT_AVATAR_UUID =
            UUID.fromString("55555555-5555-5555-5555-555555555555");
    private static final String AVATAR = "/account/avatar";
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1};
    private static final byte[] WEBP = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P', 1};

    private final MockUserAvatarService service = new MockUserAvatarService();
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new UserAvatarController(service))
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();

    @AfterEach
    void logOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void uploadsAndReplacesAvatarAndReturnsDetectedContentType() throws Exception {
        logIn();

        mvc.perform(upload("first.jpg", "image/jpeg", JPEG))
                .andExpect(status().isNoContent());
        mvc.perform(get(AVATAR))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"))
                .andExpect(header().string("Cache-Control", containsString("no-store")))
                .andExpect(content().bytes(JPEG));

        mvc.perform(upload("replacement.webp", "image/webp", WEBP))
                .andExpect(status().isNoContent());
        mvc.perform(get(AVATAR))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/webp"))
                .andExpect(header().string("Cache-Control", containsString("no-store")))
                .andExpect(content().bytes(WEBP));
    }

    @Test
    void supportsPngAndReturnsNoContentWhenNoAvatarExists() throws Exception {
        logIn();

        mvc.perform(upload("avatar.png", "image/png", PNG))
                .andExpect(status().isNoContent());
        mvc.perform(get(AVATAR))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(PNG));

        SecurityContextHolder.clearContext();
        logIn(USER_WITHOUT_AVATAR_UUID);
        mvc.perform(get(AVATAR))
                .andExpect(status().isNoContent())
                .andExpect(header().string("Cache-Control", containsString("no-store")));
    }

    @Test
    void rejectsMissingEmptyAndUnsupportedFiles() throws Exception {
        logIn();

        mvc.perform(multipart(AVATAR)).andExpect(status().isBadRequest());
        mvc.perform(upload("empty.jpg", "image/jpeg", new byte[0]))
                .andExpect(status().isBadRequest());
        mvc.perform(upload("fake.jpg", "image/jpeg", new byte[]{1, 2, 3}))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsRequestsWithoutAnAuthenticatedUser() throws Exception {
        mvc.perform(get(AVATAR)).andExpect(status().isUnauthorized());
        mvc.perform(upload("avatar.jpg", "image/jpeg", JPEG))
                .andExpect(status().isUnauthorized());
    }

    private static MockMultipartHttpServletRequestBuilder upload(
            String filename,
            String contentType,
            byte[] data
    ) {
        return multipart(AVATAR).file(new MockMultipartFile("avatar", filename, contentType, data));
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
