package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.config.AppConfig;
import org.example.com619.com619controller.config.SecurityConfig;
import org.example.com619.com619controller.repository.UsersRepository;
import org.example.com619.com619controller.security.JwtAuthFilter;
import org.example.com619.com619controller.security.JwtService;
import org.example.com619.com619controller.service.impl.PolicyDocumentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The policy documents must be readable without signing in (people read them before signing up),
 * and must be served from the packaged files in docs/policies/public.
 */
@WebMvcTest(PolicyController.class)
@Import({AppConfig.class, SecurityConfig.class, JwtAuthFilter.class, PolicyDocumentService.class})
class PolicyEndpointsTest {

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

    @Test
    void privacyPolicyIsPublic() throws Exception {
        mvc.perform(get("/api/v1/policies/privacy-policy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("privacy-policy"))
                .andExpect(jsonPath("$.content", startsWith("# Privacy Policy")))
                .andExpect(jsonPath("$.content", containsString("## 12. Changes to this policy")));
    }

    @Test
    void termsOfUseArePublic() throws Exception {
        mvc.perform(get("/api/v1/policies/terms-of-use"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("terms-of-use"))
                .andExpect(jsonPath("$.content", startsWith("# Terms of Use")))
                .andExpect(jsonPath("$.content", containsString("## 7. Changes to These Terms")));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "illegal-content-risk-assessment", "childrens-access-assessment", "childrens-risk-assessment"
    })
    void onlineSafetyAssessmentsArePublic(String name) throws Exception {
        // Signed-out visitors may read the published assessments
        mvc.perform(get("/api/v1/policies/" + name))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.content", containsString("**Date of assessment:** 12 December 2026")))
                .andExpect(jsonPath("$.content", not(containsString("Internal note"))));
    }

    @Test
    void unknownPolicyIsNotFound() throws Exception {
        mvc.perform(get("/api/v1/policies/cookie-policy"))
                .andExpect(status().isNotFound());
    }
}
