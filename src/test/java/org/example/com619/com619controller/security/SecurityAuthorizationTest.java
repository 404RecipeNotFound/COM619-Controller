package org.example.com619.com619controller.security;

import jakarta.servlet.http.Cookie;
import org.example.com619.com619controller.Com619RestController;
import org.example.com619.com619controller.RecipeDataController;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.metrics.TestMetric;
import org.example.com619.com619controller.repository.UsersRepository;
import org.example.com619.com619controller.service.impl.UsersService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        AuthenticationController.class,
        Com619RestController.class,
        RecipeDataController.class
})
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class SecurityAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private UsersService usersService;

    @MockitoBean
    private UsersRepository usersRepository;

    @MockitoBean
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private TestMetric testMetric;

    @Test
    void healthAndCsrfEndpointsArePublic() throws Exception {
        mockMvc.perform(get("/recipe/up"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/login"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/recipe/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }

    @Test
    void expiredAuthCookieDoesNotBlockPublicCsrfEndpoint() throws Exception {
        mockMvc.perform(get("/recipe/csrf")
                        .cookie(new Cookie(JwtService.AUTH_COOKIE_NAME, "expired-token")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }

    @Test
    void loginSetsHttpOnlyAuthenticationCookie() throws Exception {
        var user = User.withUsername("recipe-user")
                .password("encoded-password")
                .authorities("ROLE_USER")
                .build();
        when(authenticationManager.authenticate(any()))
                .thenReturn(UsernamePasswordAuthenticationToken.authenticated(
                        user, null, user.getAuthorities()));
        when(jwtService.generateToken(user)).thenReturn("signed-token");
        when(jwtService.createAuthCookie("signed-token"))
                .thenReturn(ResponseCookie.from(JwtService.AUTH_COOKIE_NAME, "signed-token")
                        .httpOnly(true).secure(true).sameSite("Lax").path("/").build());
        var csrfResult = mockMvc.perform(get("/recipe/csrf")).andReturn();
        Cookie csrfCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");

        mockMvc.perform(post("/recipe/login")
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "recipe-user",
                                  "password": "StrongPass1"
                                }
                                """))
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.SET_COOKIE,
                        org.hamcrest.Matchers.containsString("AUTH_TOKEN=signed-token")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE,
                        org.hamcrest.Matchers.containsString("HttpOnly")));
    }

    @Test
    void logoutExpiresAuthenticationCookieAndRequiresCsrf() throws Exception {
        var csrfResult = mockMvc.perform(get("/recipe/csrf")).andReturn();
        Cookie csrfCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
        when(jwtService.clearAuthCookie()).thenReturn(
                ResponseCookie.from(JwtService.AUTH_COOKIE_NAME, "")
                        .httpOnly(true).secure(true).sameSite("Lax").path("/").maxAge(0).build());

        mockMvc.perform(post("/recipe/logout")
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfCookie.getValue()))
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.SET_COOKIE,
                        org.hamcrest.Matchers.containsString("AUTH_TOKEN=")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE,
                        org.hamcrest.Matchers.containsString("Max-Age=0")));

        mockMvc.perform(post("/recipe/logout"))
                .andExpect(status().isForbidden());
    }

    @Test
    void applicationEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/recipe/test"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validJwtCookieAllowsApplicationEndpoint() throws Exception {
        var user = User.withUsername("recipe-user")
                .password("encoded-password")
                .authorities("ROLE_USER")
                .build();
        when(jwtService.extractUsername("valid-token")).thenReturn("recipe-user");
        when(userDetailsService.loadUserByUsername("recipe-user")).thenReturn(user);
        when(jwtService.isTokenValid("valid-token", user)).thenReturn(true);
        var databaseUser = new Users();
        databaseUser.setUsername("recipe-user");
        databaseUser.setEmail("recipe-user@example.test");
        when(usersRepository.findByUsername("recipe-user")).thenReturn(java.util.Optional.of(databaseUser));

        mockMvc.perform(get("/recipe/me")
                        .cookie(new Cookie(JwtService.AUTH_COOKIE_NAME, "valid-token")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("recipe-user"))
                .andExpect(jsonPath("$.email").value("recipe-user@example.test"));

        mockMvc.perform(get("/recipe/test")
                        .cookie(new Cookie(JwtService.AUTH_COOKIE_NAME, "valid-token")))
                .andExpect(status().isOk())
                .andExpect(content().string("test"));
    }

    @Test
    void signupIsPublicButRequiresCsrfToken() throws Exception {
        var csrfResult = mockMvc.perform(get("/recipe/csrf")).andReturn();
        Cookie csrfCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
        String csrfToken = csrfCookie.getValue();
        when(usersService.validUniqueUser("recipe-user")).thenReturn(true);
        when(usersService.validUniqueEmail("distinct@example.test")).thenReturn(true);

        mockMvc.perform(post("/recipe/signup")
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "recipe-user",
                                  "password": "StrongPass1",
                                  "emailAddress": "distinct@example.test"
                                }
                                """))
                .andExpect(status().isOk());

        var savedUser = org.mockito.ArgumentCaptor.forClass(Users.class);
        verify(usersService).createUser(savedUser.capture());
        assertEquals("recipe-user", savedUser.getValue().getUsername());
        assertEquals("distinct@example.test", savedUser.getValue().getEmail());
    }

    @Test
    void ingredientCatalogCanBeReadWithoutAuthentication() throws Exception {
        when(jdbcTemplate.queryForList(
                "SELECT id, uuid, name, description FROM recipe.ingredients ORDER BY name"))
                .thenReturn(java.util.List.of(java.util.Map.of(
                        "id", 1,
                        "uuid", "9fbf4e3e-83c4-48b3-aa48-0065d9947b5f",
                        "name", "Chickpeas",
                        "description", "Legume")));

        mockMvc.perform(get("/recipe/ingredients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Chickpeas"));
    }

    @Test
    void ingredientCreationRequiresAuthenticationAndCsrf() throws Exception {
        var csrfResult = mockMvc.perform(get("/recipe/csrf")).andReturn();
        Cookie csrfCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");

        mockMvc.perform(post("/recipe/ingredients")
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Chickpeas",
                                  "description": "Legume"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void ingredientUpdatesAndDeletesRequireAuthenticationAndCsrf() throws Exception {
        var csrfResult = mockMvc.perform(get("/recipe/csrf")).andReturn();
        Cookie csrfCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");

        mockMvc.perform(put("/recipe/ingredients/1")
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Chickpeas",
                                  "description": "Legume"
                                }
                                """))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/recipe/ingredients/1")
                        .cookie(csrfCookie)
                        .header("X-XSRF-TOKEN", csrfCookie.getValue()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/recipe/ingredients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Chickpeas\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void regularUsersCannotChangePreferenceCatalogs() throws Exception {
        var user = User.withUsername("recipe-user")
                .password("encoded-password")
                .authorities("ROLE_USER")
                .build();
        when(jwtService.extractUsername("valid-token")).thenReturn("recipe-user");
        when(userDetailsService.loadUserByUsername("recipe-user")).thenReturn(user);
        when(jwtService.isTokenValid("valid-token", user)).thenReturn(true);
        var csrfResult = mockMvc.perform(get("/recipe/csrf")).andReturn();
        Cookie csrfCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");

        mockMvc.perform(post("/recipe/preference-types")
                        .cookie(csrfCookie, new Cookie(JwtService.AUTH_COOKIE_NAME, "valid-token"))
                        .header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "diet",
                                  "description": "Diet category"
                                }
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/recipe/preference-types/1")
                        .cookie(csrfCookie, new Cookie(JwtService.AUTH_COOKIE_NAME, "valid-token"))
                        .header("X-XSRF-TOKEN", csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"diet\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/recipe/preference-types/1")
                        .cookie(csrfCookie, new Cookie(JwtService.AUTH_COOKIE_NAME, "valid-token"))
                        .header("X-XSRF-TOKEN", csrfCookie.getValue()))
                .andExpect(status().isForbidden());
    }
}
