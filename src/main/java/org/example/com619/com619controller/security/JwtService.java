package org.example.com619.com619controller.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/** Creates, parses, and validates JSON Web Tokens used for bearer authentication. */
@Service
public class JwtService {
    /** Base64-encoded signing secret configured for the application. */
    @Value("${app.jwt.secret}")
    private String secretKey;

    /** Configured token lifetime in milliseconds. */
    @Value("${app.jwt.expiration}")
    private long jwtExpiration;

    /**
     * Extracts the subject username from a signed token.
     *
     * @param token signed JWT to inspect
     * @return username stored as the token subject
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts a claim from a signed token using the supplied resolver.
     *
     * @param token signed JWT to inspect
     * @param claimsResolver function that selects a value from the parsed claims
     * @param <T> type returned by the claim resolver
     * @return value selected by the resolver
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Generates a signed token for a user without additional claims.
     *
     * @param userDetails authenticated user's details
     * @return signed JWT for the user
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Generates a signed token for a user with additional claims.
     *
     * @param extraClaims claims to include in the token
     * @param userDetails authenticated user's details
     * @return signed JWT containing the supplied claims
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpiration);
    }

    /**
     * Returns the configured token lifetime.
     *
     * @return token lifetime in milliseconds
     */
    public long getExpirationTime() {
        return jwtExpiration;
    }

    /**
     * Builds and signs a token with the supplied claims and lifetime.
     *
     * @param extraClaims additional claims to include
     * @param userDetails user represented by the token
     * @param expiration token lifetime in milliseconds
     * @return compact signed JWT
     */
    private String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            long expiration
    ) {
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Checks whether the token subject matches the user and the token has not expired.
     *
     * @param token signed JWT to validate
     * @param userDetails user expected to be represented by the token
     * @return {@code true} if the subject matches and the token is still valid
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    /**
     * Checks whether the token expiration is earlier than the current time.
     *
     * @param token signed JWT to inspect
     * @return {@code true} if the token has expired
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Reads the expiration claim from a token.
     *
     * @param token signed JWT to inspect
     * @return token expiration time
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Parses claims after verifying the token signature.
     *
     * @param token signed JWT to parse
     * @return claims contained in the token
     */
    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Decodes the configured secret and creates the HMAC signing key.
     *
     * @return key used to sign and verify JWTs
     */
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
