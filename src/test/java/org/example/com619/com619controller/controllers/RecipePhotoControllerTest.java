package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.policy.TestImages;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.service.impl.mock.MockRecipePhotoService;
import org.example.com619.com619controller.service.impl.mock.MockRecipeService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RecipePhotoControllerTest {

    private static final UUID RECIPE = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID AUTHOR = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final String PHOTOS = "/recipe/" + RECIPE + "/photos";
    private static final byte[] JPEG = TestImages.jpeg(4, 3);

    private final MockRecipePhotoService service = new MockRecipePhotoService(new MockRecipeService());
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new RecipePhotoController(service))
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();

    @AfterEach
    void logOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void uploadsPhoto() throws Exception {
        logInAsAuthor();

        mvc.perform(multipart(PHOTOS).file(new MockMultipartFile("photo", JPEG)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uuid").isNotEmpty())
                .andExpect(jsonPath("$.orderId").value(1));
    }

    @Test
    void uploadsWebpPhotoUsingSharedImagePolicy() throws Exception {
        logInAsAuthor();
        byte[] webp = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P', 1};

        mvc.perform(multipart(PHOTOS)
                        .file(new MockMultipartFile("photo", "photo.webp", "image/webp", webp)))
                .andExpect(status().isCreated());
    }

    @Test
    void missingOrEmptyFileIsBadRequest() throws Exception {
        logInAsAuthor();

        mvc.perform(multipart(PHOTOS)).andExpect(status().isBadRequest());
        mvc.perform(multipart(PHOTOS).file(new MockMultipartFile("photo", new byte[0])))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deletesPhoto() throws Exception {
        UUID photo = service.addPhoto(RECIPE, AUTHOR, JPEG).uuid();
        logInAsAuthor();

        mvc.perform(delete(PHOTOS + "/" + photo)).andExpect(status().isNoContent());
        mvc.perform(delete(PHOTOS + "/" + photo)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsRequestsWithoutUser() throws Exception {
        mvc.perform(multipart(PHOTOS).file(new MockMultipartFile("photo", JPEG)))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete(PHOTOS + "/" + UUID.randomUUID())).andExpect(status().isUnauthorized());
    }

    private void logInAsAuthor() {
        Users user = new Users();
        user.setId(1L);
        ReflectionTestUtils.setField(user, "uuid", AUTHOR);
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }
}
