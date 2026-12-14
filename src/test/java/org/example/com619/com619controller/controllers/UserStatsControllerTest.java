package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.service.impl.mock.MockRecipeCommentService;
import org.example.com619.com619controller.service.impl.mock.MockRecipeService;
import org.example.com619.com619controller.service.impl.mock.MockUserStatsService;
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

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserStatsControllerTest {

    private static final String STATS = "/recipe/me/stats";

    private final MockRecipeService recipeService = new MockRecipeService();
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new UserStatsController(
                    new MockUserStatsService(recipeService, new MockRecipeCommentService(recipeService))))
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();

    @AfterEach
    void logOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void returnsFifteenDaysByDefault() throws Exception {
        logIn();

        mvc.perform(get(STATS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sharedRecipes").value(1))
                .andExpect(jsonPath("$.totalLikes").value(14))
                .andExpect(jsonPath("$.totalFavourites").value(5))
                .andExpect(jsonPath("$.totalComments").value(2))
                .andExpect(jsonPath("$.likesPreviousPeriod").value(4))
                .andExpect(jsonPath("$.dailyLikes.length()").value(15))
                .andExpect(jsonPath("$.recipes[0].recipeUuid").value("11111111-1111-1111-1111-111111111111"));
    }

    @Test
    void usesRequestedDaysAndTimeZone() throws Exception {
        logIn();
        String today = LocalDate.now(ZoneId.of("Pacific/Kiritimati")).toString();

        mvc.perform(get(STATS).param("days", "3").param("timeZone", "Pacific/Kiritimati"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dailyLikes.length()").value(3))
                .andExpect(jsonPath("$.dailyLikes[2].date").value(today));
    }

    @ParameterizedTest
    @ValueSource(strings = {"?days=0", "?days=366", "?days=abc", "?timeZone=Nowhere"})
    void rejectsInvalidParameters(String query) throws Exception {
        logIn();

        mvc.perform(get(STATS + query)).andExpect(status().isBadRequest());
    }

    @Test
    void rejectsRequestsWithoutUser() throws Exception {
        mvc.perform(get(STATS)).andExpect(status().isUnauthorized());
    }

    private void logIn() {
        Users user = new Users();
        user.setId(1L);
        ReflectionTestUtils.setField(user, "uuid", UUID.fromString("22222222-2222-2222-2222-222222222222"));
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }
}
