package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.config.AppConfig;
import org.example.com619.com619controller.config.SecurityConfig;
import org.example.com619.com619controller.repository.UsersRepository;
import org.example.com619.com619controller.security.JwtAuthFilter;
import org.example.com619.com619controller.security.JwtService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The Vue app's pages must load when opened directly (a new tab, a refresh or a bookmark), without
 * signing in, because the browser sends no JWT when it loads a page.
 */
@WebMvcTest(SpaPageController.class)
@Import({AppConfig.class, SecurityConfig.class, JwtAuthFilter.class})
class SpaPageControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsersRepository usersRepository;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @ParameterizedTest
    @ValueSource(strings = {
            "/policies/terms-of-use",
            "/policies/privacy-policy",
            "/auth",
            "/forbidden",
            "/recipes/12",
            "/recipes/new",
            "/recipes/12/edit",
            "/profile",
            "/profile/recipes",
            "/profile/stats",
    })
    void appPagesServeTheAppShell(String path) throws Exception {
        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
    }
}
