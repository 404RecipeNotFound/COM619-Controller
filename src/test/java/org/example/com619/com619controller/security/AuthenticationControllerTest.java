package org.example.com619.com619controller.security;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.UsersRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthenticationControllerTest {

    private final AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
    private final JwtService jwtService = mock(JwtService.class);
    private final UsersRepository usersRepository = mock(UsersRepository.class);
    private final AuthenticationController controller =
            new AuthenticationController(authenticationManager, jwtService, usersRepository);

    @Test
    void successfulLoginSetsAuthenticationCookieWithoutReturningTokenInBody() {
        var user = User.withUsername("recipe-user")
                .password("encoded-password")
                .authorities("ROLE_USER")
                .build();
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                user, null, user.getAuthorities());
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(jwtService.generateToken(user)).thenReturn("signed-jwt");
        when(jwtService.createAuthCookie("signed-jwt"))
                .thenReturn(org.springframework.http.ResponseCookie.from("AUTH_TOKEN", "signed-jwt")
                        .httpOnly(true).secure(true).sameSite("Lax").path("/").build());
        var servletResponse = new MockHttpServletResponse();

        var response = controller.login(
                new AuthenticationController.LoginRequest("recipe-user", "secret-password"),
                servletResponse);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        assertTrue(servletResponse.getHeader(HttpHeaders.SET_COOKIE).contains("HttpOnly"));
        assertTrue(servletResponse.getHeader(HttpHeaders.SET_COOKIE).contains("Secure"));
    }

    @Test
    void invalidCredentialsReturnUnauthorized() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        var response = controller.login(
                new AuthenticationController.LoginRequest("recipe-user", "wrong-password"),
                new MockHttpServletResponse());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void incompleteLoginRequestReturnsBadRequest() {
        var response = controller.login(
                new AuthenticationController.LoginRequest(" ", "password"),
                new MockHttpServletResponse());

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(authenticationManager, jwtService);
    }

    @Test
    void currentUserReturnsDistinctUsernameAndEmail() {
        var user = new Users();
        user.setUsername("recipe-user");
        user.setEmail("recipe-user@example.test");
        when(usersRepository.findByUsername("recipe-user")).thenReturn(Optional.of(user));
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("recipe-user");

        var response = controller.currentUser(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("recipe-user", response.getBody().username());
        assertEquals("recipe-user@example.test", response.getBody().email());
    }
}
