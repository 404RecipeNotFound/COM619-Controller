package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.service.impl.mock.MockUserProfileService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserProfileControllerTest {

    private static final UUID USER_UUID = UUID.fromString("66666666-6666-6666-6666-666666666666");
    private static final String PROFILE = "/account/profile";
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new UserProfileController(new MockUserProfileService()))
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
            .build();

    @AfterEach
    void logOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void updatesNamesAndReturnsOnlySafeProfileFields() throws Exception {
        logIn();

        mvc.perform(put(PROFILE)
                        .contentType("application/json")
                        .content("""
                                {"firstName":"  Zoë 李  ","surname":"  O'Connor-Smith "}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(USER_UUID.toString()))
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.firstName").value("Zoë 李"))
                .andExpect(jsonPath("$.surname").value("O'Connor-Smith"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.profilePictureThumbnail").doesNotExist());
    }

    @Test
    void rejectsInvalidNamesAndUnauthenticatedRequests() throws Exception {
        logIn();
        mvc.perform(put(PROFILE)
                        .contentType("application/json")
                        .content("""
                                {"firstName":" ","surname":"User"}
                                """))
                .andExpect(status().isBadRequest());

        SecurityContextHolder.clearContext();
        mvc.perform(put(PROFILE)
                        .contentType("application/json")
                        .content("""
                                {"firstName":"Test","surname":"User"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deletesOwnAccountAndRejectsUnauthenticatedDelete() throws Exception {
        logIn();
        mvc.perform(delete(PROFILE)).andExpect(status().isNoContent());

        SecurityContextHolder.clearContext();
        mvc.perform(delete(PROFILE)).andExpect(status().isUnauthorized());
    }

    private void logIn() {
        Users user = new Users();
        ReflectionTestUtils.setField(user, "uuid", USER_UUID);
        user.setEmail("user@example.com");
        user.setFirstName("Before");
        user.setSurname("Update");
        user.setCreatedAt(LocalDateTime.of(2024, 1, 2, 3, 4));
        user.setPassword("never-return-this");
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }
}
