package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.service.impl.mock.MockRecipeService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RecipeEditorControllerTest {

    private static final String RECIPE = "/recipe/11111111-1111-1111-1111-111111111111";
    private static final String AUTHOR = "22222222-2222-2222-2222-222222222222";

    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new RecipeEditorController(new MockRecipeService()))
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();

    @AfterEach
    void logOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getsRecipe() throws Exception {
        logInAsAuthor();

        mvc.perform(get(RECIPE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Spiced Shortbread"))
                .andExpect(jsonPath("$.isDraft").value(false))
                .andExpect(jsonPath("$.steps.length()").value(3));
    }

    @Test
    void listsOwnRecipesIncludingDrafts() throws Exception {
        logInAsAuthor();

        mvc.perform(get("/recipe/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[?(@.isDraft == true)]").exists())
                .andExpect(jsonPath("$.content[?(@.isDraft == false)]").exists());
    }

    @Test
    void ownRecipesRejectsBadPaging() throws Exception {
        logInAsAuthor();

        mvc.perform(get("/recipe/me").param("page", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/recipe/me").param("size", "0")).andExpect(status().isBadRequest());
    }

    @Test
    void createsDraftForCurrentUserWithoutBody() throws Exception {
        logInAsAuthor();

        mvc.perform(post("/recipe"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.authorUuid").value(AUTHOR))
                .andExpect(jsonPath("$.isDraft").value(true));
    }

    @Test
    void updatesRecipe() throws Exception {
        logInAsAuthor();

        mvc.perform(put(RECIPE).contentType(MediaType.APPLICATION_JSON).content("""
                        {"title": "Renamed", "isPublic": false, "isDraft": true, "steps": [], "ingredients": []}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Renamed"))
                .andExpect(jsonPath("$.steps").isEmpty());
    }

    @Test
    void updateWithoutBodyIsBadRequest() throws Exception {
        logInAsAuthor();

        mvc.perform(put(RECIPE).contentType(MediaType.APPLICATION_JSON)).andExpect(status().isBadRequest());
    }

    @Test
    void deletesRecipe() throws Exception {
        logInAsAuthor();

        mvc.perform(delete(RECIPE)).andExpect(status().isNoContent());
        mvc.perform(get(RECIPE)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsRequestsWithoutUser() throws Exception {
        mvc.perform(get(RECIPE)).andExpect(status().isUnauthorized());
        mvc.perform(get("/recipe/me")).andExpect(status().isUnauthorized());
        mvc.perform(post("/recipe")).andExpect(status().isUnauthorized());
        mvc.perform(put(RECIPE).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete(RECIPE)).andExpect(status().isUnauthorized());
    }

    private void logInAsAuthor() {
        Users user = new Users();
        user.setId(1L);
        ReflectionTestUtils.setField(user, "uuid", UUID.fromString(AUTHOR));
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }
}
