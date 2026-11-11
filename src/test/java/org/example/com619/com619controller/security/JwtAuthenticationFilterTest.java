package org.example.com619.com619controller.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    private static final String SECRET =
            "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";
    private final JwtService jwtService = new JwtService(SECRET, 15, false);
    private final AuthenticationEntryPoint entryPoint = mock(AuthenticationEntryPoint.class);
    private final UserDetailsService userDetailsService = username -> User.withUsername(username)
            .password("encoded")
            .authorities("ROLE_USER")
            .build();
    private final JwtAuthenticationFilter filter =
            new JwtAuthenticationFilter(jwtService, userDetailsService, entryPoint);

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void validCookieAuthenticatesRequest() throws ServletException, IOException {
        var user = User.withUsername("recipe-user")
                .password("encoded")
                .authorities("ROLE_USER")
                .build();
        String token = jwtService.generateToken(user);
        var request = new MockHttpServletRequest();
        request.setServletPath("/recipe/test");
        request.setRequestURI("/recipe/test");
        request.setCookies(new Cookie(JwtService.AUTH_COOKIE_NAME, token));
        var response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertTrue(SecurityContextHolder.getContext().getAuthentication().isAuthenticated());
        verify(chain).doFilter(request, response);
        verifyNoInteractions(entryPoint);
    }

    @Test
    void invalidCookieIsRejectedWithoutCallingApplication() throws ServletException, IOException {
        var request = new MockHttpServletRequest();
        request.setServletPath("/recipe/test");
        request.setRequestURI("/recipe/test");
        request.setCookies(new Cookie(JwtService.AUTH_COOKIE_NAME, "not-a-jwt"));
        var response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(entryPoint).commence(eq(request), eq(response), any());
        verifyNoInteractions(chain);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
