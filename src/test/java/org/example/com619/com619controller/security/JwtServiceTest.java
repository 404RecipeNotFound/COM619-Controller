package org.example.com619.com619controller.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = Base64.getEncoder().encodeToString(
            "0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));

    private final JwtService jwtService = new JwtService(SECRET, 15, true);

    @Test
    void generatedTokenCanBeValidatedAndSetsSecureHttpOnlyCookie() {
        var user = User.withUsername("recipe-user")
                .password("encoded-password")
                .authorities("ROLE_USER")
                .build();

        String token = jwtService.generateToken(user);

        assertEquals("recipe-user", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, user));

        var cookie = jwtService.createAuthCookie(token);
        assertEquals(JwtService.AUTH_COOKIE_NAME, cookie.getName());
        assertTrue(cookie.isHttpOnly());
        assertTrue(cookie.isSecure());
        assertEquals("Lax", cookie.getSameSite());
        assertEquals("/", cookie.getPath());
    }

    @Test
    void rejectsExpiredTokens() {
        var key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET));
        Date issuedAt = new Date(System.currentTimeMillis() - 120_000);
        Date expiration = new Date(System.currentTimeMillis() - 60_000);
        String expiredToken = Jwts.builder()
                .subject("recipe-user")
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(key)
                .compact();

        assertThrows(ExpiredJwtException.class, () -> jwtService.extractUsername(expiredToken));
    }

    @Test
    void rejectsTokensSignedByAnotherKey() {
        var otherService = new JwtService(
                Base64.getEncoder().encodeToString(
                        "abcdef0123456789abcdef0123456789".getBytes(StandardCharsets.UTF_8)),
                15,
                true);
        String token = otherService.generateToken(
                User.withUsername("recipe-user").password("encoded").authorities("ROLE_USER").build());

        assertThrows(SignatureException.class, () -> jwtService.extractUsername(token));
    }

    @Test
    void rejectsWeakSigningKeys() {
        String weakSecret = Base64.getEncoder().encodeToString("too-short".getBytes(StandardCharsets.UTF_8));

        assertThrows(IllegalArgumentException.class, () -> new JwtService(weakSecret, 15, false));
    }

    @Test
    void clearCookieExpiresTheHttpOnlyAuthCookie() {
        var cookie = jwtService.clearAuthCookie();

        assertEquals(JwtService.AUTH_COOKIE_NAME, cookie.getName());
        assertEquals("", cookie.getValue());
        assertEquals(0, cookie.getMaxAge().getSeconds());
        assertTrue(cookie.isHttpOnly());
        assertTrue(cookie.isSecure());
    }
}
