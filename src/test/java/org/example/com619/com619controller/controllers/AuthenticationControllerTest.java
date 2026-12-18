package org.example.com619.com619controller.controllers;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.example.com619.com619controller.config.AppConfig;
import org.example.com619.com619controller.config.SecurityConfig;
import org.example.com619.com619controller.entity.UsersLoginModel;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.UsersRepository;
import org.example.com619.com619controller.security.JwtAuthFilter;
import org.example.com619.com619controller.security.JwtService;
import org.example.com619.com619controller.service.impl.UsersService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(AuthenticationController.class)
@Import({AppConfig.class, SecurityConfig.class, JwtAuthFilter.class})
public class AuthenticationControllerTest {


        @Autowired
        private MockMvc mvc;

        @MockitoBean
        private JwtService jwtService;

        @MockitoBean
        private UsersService usersService;

        @MockitoBean
        private UsersRepository usersRepository;

        @MockitoBean
        private UserDetailsService userDetailsService;

        @MockitoBean
        private AuthenticationManager authenticationManager;

        @MockitoBean
        private MeterRegistry meterRegistry;

        private final SimpleMeterRegistry testMetrics = new SimpleMeterRegistry();

        @BeforeEach
        void configureMetrics() {
                when(meterRegistry.timer(anyString()))
                        .thenAnswer(invocation -> testMetrics.timer(invocation.getArgument(0)));
                when(meterRegistry.counter(anyString()))
                        .thenAnswer(invocation -> testMetrics.counter(invocation.getArgument(0)));
        }

        @Test
        void testMeEndpoint() throws Exception {
            mvc.perform(get("/api/v1/auth/me"))
                    .andExpect(status().isForbidden());

        }

        @Test
        void authenticatedUser_shouldReturn200() throws Exception {
                Users user = new Users();
                user.setEmail("user@example.com");
                user.setPassword("P@ssw0rd1");
                user.setFirstName("First");
                user.setSurname("Surname");
                user.setId(42L);


                TestingAuthenticationToken authentication =
                        new TestingAuthenticationToken(user, null);

                authentication.setAuthenticated(true);

                mvc.perform(get("/api/v1/auth/me")
                                .with(authentication(authentication)))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.uuid").value(user.getUuid().toString()))
                        .andExpect(jsonPath("$.id").doesNotExist())
                        .andExpect(jsonPath("$.email").value("user@example.com"))
                        .andExpect(jsonPath("$.firstName").value("First"))
                        .andExpect(jsonPath("$.surname").value("Surname"));

                SecurityContextHolder.clearContext();

        }

        @Test
        void testSignup() throws Exception {

                Users user = new Users();
                user.setEmail("Test@Email.com");
                user.setPassword("P@ssw0rd123");
                user.setFirstName("John");
                user.setSurname("Doe");
                user.setId(42L);

                when(usersService.createUser(any(Users.class))).thenReturn(user);

                mvc.perform(post("/api/v1/auth/signup")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                {
                    "firstName": "John",
                    "surname": "Doe",
                    "emailAddress": "Test@Email.com",
                    "password": "P@ssw0rd123",
                    "agreedToPrivacyPolicy": true,
                    "agreedToTermsOfService": true
                }
                """))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.uuid").value(user.getUuid().toString()))
                        .andExpect(jsonPath("$.id").doesNotExist())
                        .andExpect(jsonPath("$.password").doesNotExist())
                        .andExpect(jsonPath("$.profilePictureThumbnail").doesNotExist())
                        .andExpect(jsonPath("$.authorities").doesNotExist())
                        .andExpect(jsonPath("$.username").doesNotExist())
                        .andExpect(jsonPath("$.enabled").doesNotExist())
                        .andExpect(jsonPath("$.email").value("Test@Email.com"))
                        .andExpect(jsonPath("$.firstName").value("John"))
                        .andExpect(jsonPath("$.surname").value("Doe"));

        }

        @Test
        void testSignup_recordsWhenPoliciesWereAccepted() throws Exception {
                when(usersService.createUser(any(Users.class))).thenAnswer(inv -> inv.getArgument(0));

                mvc.perform(signup("""
                {
                    "emailAddress": "Test@Email.com",
                    "password": "P@ssw0rd123",
                    "agreedToPrivacyPolicy": true,
                    "agreedToTermsOfService": true
                }
                """))
                        .andExpect(status().isOk());

                ArgumentCaptor<Users> saved = ArgumentCaptor.forClass(Users.class);
                verify(usersService).createUser(saved.capture());
                assertNotNull(saved.getValue().getPrivacyPolicyAcceptedAt());
                assertNotNull(saved.getValue().getTermsOfServiceAcceptedAt());
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "\"agreedToPrivacyPolicy\": false, \"agreedToTermsOfService\": true",
                "\"agreedToPrivacyPolicy\": true, \"agreedToTermsOfService\": false",
                "\"agreedToTermsOfService\": true",
                "\"agreedToPrivacyPolicy\": true",
                "\"agreedToPrivacyPolicy\": null, \"agreedToTermsOfService\": null"
        })
        void testSignup_withoutAgreeingToBothPolicies_isRejected(String consentFields) throws Exception {
                mvc.perform(signup("""
                {
                    "emailAddress": "Test@Email.com",
                    "password": "P@ssw0rd123",
                    %s
                }
                """.formatted(consentFields)))
                        .andExpect(status().isBadRequest());

                verify(usersService, never()).createUser(any(Users.class));
        }

        private static MockHttpServletRequestBuilder signup(String body) {
                return post("/api/v1/auth/signup")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body);
        }

        @Test
        void testLogin() throws Exception {


                Users user = new Users();
                user.setEmail("Test@Email.com");
                user.setPassword("P@ssw0rd123");
                user.setFirstName("John");
                user.setSurname("Doe");
                user.setId(42L);

                when(usersRepository.findByEmail(any(String.class))).thenReturn(Optional.of(user));

                when(jwtService.generateToken(any(Users.class))).thenReturn("TOKEN.123.456");
                when(jwtService.getExpirationTime())
                        .thenReturn(3600000L);


                mvc.perform(post("/api/v1/auth/login")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                {
                    "emailAddress": "Test@Email.com",
                    "password": "P@ssw0rd123"
                }
                """))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.token").value("TOKEN.123.456"))
                        .andExpect(jsonPath("$.expiresIn").value(3600000));

                assertEquals(1, testMetrics.timer("auth.login.duration").count());
                assertEquals(1, testMetrics.counter("auth.login.success.count").count());
        }

        @Test
        void failedLoginIncrementsFailureCounter() {
                when(authenticationManager.authenticate(any()))
                        .thenThrow(new BadCredentialsException("Bad credentials"));
                AuthenticationController controller = new AuthenticationController(
                        jwtService, usersRepository, authenticationManager, usersService, meterRegistry);
                UsersLoginModel invalidCredentials = new UsersLoginModel("user@example.com", "wrong-password");

                assertThrows(BadCredentialsException.class,
                        () -> controller.authenticate(invalidCredentials));

                assertEquals(1, testMetrics.counter("auth.login.failure.count").count());
        }


    }


