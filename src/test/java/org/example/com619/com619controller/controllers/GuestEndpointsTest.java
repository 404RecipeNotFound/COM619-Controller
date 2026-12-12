package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.config.AppConfig;
import org.example.com619.com619controller.config.SecurityConfig;
import org.example.com619.com619controller.repository.UsersRepository;
import org.example.com619.com619controller.security.JwtAuthFilter;
import org.example.com619.com619controller.security.JwtService;
import org.example.com619.com619controller.service.GuestRecipeTileServiceInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Runs the real security rules (unlike {@link GuestControllerTest}, which calls the controller
 * directly): guest routes must be readable by signed-out visitors, and nothing else may be.
 */
@WebMvcTest(GuestController.class)
@Import({AppConfig.class, SecurityConfig.class, JwtAuthFilter.class})
class GuestEndpointsTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private GuestRecipeTileServiceInterface guestRecipeTileService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsersRepository usersRepository;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @BeforeEach
    void setUp() {
        when(guestRecipeTileService.getRecipeTiles(any(Pageable.class))).thenReturn(Page.empty());
    }

    @Test
    void recipeTilesArePublic() throws Exception {
        mvc.perform(get("/api/v1/guest/tiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void guestRoutesAreReadOnly() throws Exception {
        mvc.perform(post("/api/v1/guest/tiles"))
                .andExpect(status().is(anyOf(is(401), is(403))));
    }

    @Test
    void otherRoutesStillNeedSignIn() throws Exception {
        mvc.perform(get("/api/v1/recipe/00000000-0000-4000-8000-000000000001"))
                .andExpect(status().is(anyOf(is(401), is(403))));
        mvc.perform(get("/api/v1/user/00000000-0000-4000-8000-000000000001/profile-picture"))
                .andExpect(status().is(anyOf(is(401), is(403))));
    }
}
