package org.example.com619.com619controller.security;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.servlet.HandlerExceptionResolver;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

class JwtAuthFilterTest {

    private static final String TOKEN = "header.payload.signature";
    private static final String EMAIL = "alice@example.com";

    private JwtService jwtService;
    private UserDetailsService userDetailsService;
    private HandlerExceptionResolver exceptionResolver;
    private FilterChain chain;
    private JwtAuthFilter filter;

    private final MockHttpServletResponse response = new MockHttpServletResponse();
    private final UserDetails alice = User.withUsername(EMAIL).password("unused").build();

    @BeforeEach
    void setUp() {
        jwtService = mock(JwtService.class);
        userDetailsService = mock(UserDetailsService.class);
        exceptionResolver = mock(HandlerExceptionResolver.class);
        chain = mock(FilterChain.class);
        filter = new JwtAuthFilter(jwtService, userDetailsService, exceptionResolver);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void requestWithoutAuthorizationHeaderPassesThroughUnauthenticated() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verifyNoInteractions(jwtService);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void nonBearerHeaderPassesThroughUnauthenticated() throws Exception {
        MockHttpServletRequest request = withHeader("Basic dXNlcjpwYXNz");

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verifyNoInteractions(jwtService);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void validTokenAuthenticatesTheUser() throws Exception {
        MockHttpServletRequest request = withHeader("Bearer " + TOKEN);
        when(jwtService.extractUsername(TOKEN)).thenReturn(EMAIL);
        when(userDetailsService.loadUserByUsername(EMAIL)).thenReturn(alice);
        when(jwtService.isTokenValid(TOKEN, alice)).thenReturn(true);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        assertSame(alice, SecurityContextHolder.getContext().getAuthentication().getPrincipal());
    }

    @Test
    void invalidTokenLeavesTheRequestUnauthenticated() throws Exception {
        MockHttpServletRequest request = withHeader("Bearer " + TOKEN);
        when(jwtService.extractUsername(TOKEN)).thenReturn(EMAIL);
        when(userDetailsService.loadUserByUsername(EMAIL)).thenReturn(alice);
        when(jwtService.isTokenValid(TOKEN, alice)).thenReturn(false);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void tokenWithoutUsernameIsIgnored() throws Exception {
        MockHttpServletRequest request = withHeader("Bearer " + TOKEN);
        when(jwtService.extractUsername(TOKEN)).thenReturn(null);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verifyNoInteractions(userDetailsService);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void alreadyAuthenticatedRequestIsNotReauthenticated() throws Exception {
        TestingAuthenticationToken existing = new TestingAuthenticationToken("someone", null);
        SecurityContextHolder.getContext().setAuthentication(existing);
        MockHttpServletRequest request = withHeader("Bearer " + TOKEN);
        when(jwtService.extractUsername(TOKEN)).thenReturn(EMAIL);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verifyNoInteractions(userDetailsService);
        assertSame(existing, SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void tokenErrorsAreHandedToTheExceptionResolver() throws Exception {
        MockHttpServletRequest request = withHeader("Bearer " + TOKEN);
        RuntimeException failure = new RuntimeException("bad token");
        when(jwtService.extractUsername(TOKEN)).thenThrow(failure);

        filter.doFilter(request, response, chain);

        verify(exceptionResolver).resolveException(eq(request), eq(response), isNull(), eq(failure));
        verify(chain, never()).doFilter(any(), any());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    private static MockHttpServletRequest withHeader(String authorization) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", authorization);
        return request;
    }
}
