package org.example.com619.com619controller.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final long ONE_HOUR = 3_600_000L;

    private JwtService jwtService;
    private final UserDetails alice = user("alice@example.com");

    @BeforeEach
    void setUp() {
        jwtService = serviceWith(secret('a'), ONE_HOUR);
    }

    @Test
    void generatedTokenCarriesTheUsername() {
        String token = jwtService.generateToken(alice);

        assertEquals("alice@example.com", jwtService.extractUsername(token));
    }

    @Test
    void generatedTokenCarriesExtraClaims() {
        String token = jwtService.generateToken(Map.of("role", "chef"), alice);

        assertEquals("chef", jwtService.extractClaim(token, claims -> claims.get("role", String.class)));
    }

    @Test
    void tokenExpiresAfterTheConfiguredTime() {
        String token = jwtService.generateToken(alice);

        long issued = jwtService.extractClaim(token, Claims::getIssuedAt).getTime();
        long expires = jwtService.extractClaim(token, Claims::getExpiration).getTime();
        assertEquals(ONE_HOUR, expires - issued);
        assertEquals(ONE_HOUR, jwtService.getExpirationTime());
    }

    @Test
    void tokenIsValidForItsOwnUser() {
        String token = jwtService.generateToken(alice);

        assertTrue(jwtService.isTokenValid(token, alice));
    }

    @Test
    void tokenIsNotValidForAnotherUser() {
        String token = jwtService.generateToken(alice);

        assertFalse(jwtService.isTokenValid(token, user("bob@example.com")));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService expiring = serviceWith(secret('a'), -1_000L);
        String token = expiring.generateToken(alice);

        assertThrows(ExpiredJwtException.class, () -> expiring.isTokenValid(token, alice));
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        String token = serviceWith(secret('b'), ONE_HOUR).generateToken(alice);

        assertThrows(SignatureException.class, () -> jwtService.extractUsername(token));
    }

    private static JwtService serviceWith(String secret, long expiration) {
        JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "secretKey", secret);
        ReflectionTestUtils.setField(service, "jwtExpiration", expiration);
        return service;
    }

    /** A Base64 HS256 key: 32 bytes of the given character. */
    private static String secret(char fill) {
        return Base64.getEncoder().encodeToString(String.valueOf(fill).repeat(32).getBytes());
    }

    private static UserDetails user(String email) {
        return User.withUsername(email).password("unused").build();
    }
}
