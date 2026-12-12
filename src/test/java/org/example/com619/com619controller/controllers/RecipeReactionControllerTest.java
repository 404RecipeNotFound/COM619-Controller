package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.service.impl.mock.MockRecipeReactionService;
import org.example.com619.com619controller.service.impl.mock.MockRecipeService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RecipeReactionControllerTest {

    private static final String REACTIONS = "/recipe/11111111-1111-1111-1111-111111111111/reactions";

    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new RecipeReactionController(new MockRecipeReactionService(new MockRecipeService())))
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();

    @AfterEach
    void logOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void addsAndRemovesLike() throws Exception {
        logIn();

        mvc.perform(put(REACTIONS + "/like"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.likesCount").value(2))
                .andExpect(jsonPath("$.favouritesCount").value(1))
                .andExpect(jsonPath("$.isLiked").value(true))
                .andExpect(jsonPath("$.isFavourited").value(false));
        mvc.perform(delete(REACTIONS + "/like")).andExpect(status().isNoContent());
        mvc.perform(get(REACTIONS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.likesCount").value(1))
                .andExpect(jsonPath("$.isLiked").value(false));
    }

    @Test
    void addsAndRemovesFavourite() throws Exception {
        logIn();

        mvc.perform(put(REACTIONS + "/favourite"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.likesCount").value(1))
                .andExpect(jsonPath("$.favouritesCount").value(2))
                .andExpect(jsonPath("$.isLiked").value(false))
                .andExpect(jsonPath("$.isFavourited").value(true));
        mvc.perform(delete(REACTIONS + "/favourite")).andExpect(status().isNoContent());
        mvc.perform(get(REACTIONS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favouritesCount").value(1))
                .andExpect(jsonPath("$.isFavourited").value(false));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/like", "/favourite"})
    void rejectsRequestsWithoutUser(String reaction) throws Exception {
        mvc.perform(get(REACTIONS)).andExpect(status().isUnauthorized());
        mvc.perform(put(REACTIONS + reaction)).andExpect(status().isUnauthorized());
        mvc.perform(delete(REACTIONS + reaction)).andExpect(status().isUnauthorized());
    }

    private void logIn() {
        Users user = new Users();
        user.setId(1L);
        ReflectionTestUtils.setField(user, "uuid", UUID.fromString("22222222-2222-2222-2222-222222222222"));
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }
}
