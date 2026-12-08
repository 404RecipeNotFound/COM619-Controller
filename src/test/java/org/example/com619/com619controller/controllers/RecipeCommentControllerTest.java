package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.service.impl.mock.MockRecipeCommentService;
import org.example.com619.com619controller.service.impl.mock.MockRecipeService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RecipeCommentControllerTest {

    private static final String RECIPE_AUTHOR = "22222222-2222-2222-2222-222222222222";
    private static final String COMMENTS = "/recipe/11111111-1111-1111-1111-111111111111/comments";
    private static final String COMMENT = COMMENTS + "/44444444-4444-4444-4444-444444444444";

    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new RecipeCommentController(new MockRecipeCommentService(new MockRecipeService())))
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();

    @AfterEach
    void logOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void listsComments() throws Exception {
        logInAsRecipeAuthor();

        mvc.perform(get(COMMENTS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].isPinned").value(true))
                .andExpect(jsonPath("$[0].replies.length()").value(1));
    }

    @Test
    void addsCommentAsCurrentUser() throws Exception {
        logInAsRecipeAuthor();

        mvc.perform(post(COMMENTS).contentType(MediaType.APPLICATION_JSON).content("{\"value\": \"Thanks\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.value").value("Thanks"))
                .andExpect(jsonPath("$.authorUuid").value(RECIPE_AUTHOR));
    }

    @Test
    void unpinsComment() throws Exception {
        logInAsRecipeAuthor();

        mvc.perform(patch(COMMENT).contentType(MediaType.APPLICATION_JSON).content("{\"isPinned\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isPinned").value(false));
    }

    @Test
    void deletesComment() throws Exception {
        logInAsRecipeAuthor();

        mvc.perform(delete(COMMENT)).andExpect(status().isNoContent());
        mvc.perform(delete(COMMENT)).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"value\": \"  \"}"})
    void rejectsBlankText(String body) throws Exception {
        logInAsRecipeAuthor();

        mvc.perform(post(COMMENTS).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        mvc.perform(patch(COMMENT).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsRequestsWithoutUser() throws Exception {
        mvc.perform(get(COMMENTS)).andExpect(status().isUnauthorized());
        mvc.perform(post(COMMENTS).contentType(MediaType.APPLICATION_JSON).content("{\"value\": \"Hi\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(patch(COMMENT).contentType(MediaType.APPLICATION_JSON).content("{\"isPinned\": false}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete(COMMENT)).andExpect(status().isUnauthorized());
    }

    private void logInAsRecipeAuthor() {
        Users user = new Users();
        user.setId(1L);
        ReflectionTestUtils.setField(user, "uuid", UUID.fromString(RECIPE_AUTHOR));
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }
}
