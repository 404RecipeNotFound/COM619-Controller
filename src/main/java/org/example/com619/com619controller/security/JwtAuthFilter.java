package org.example.com619.com619controller.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

/** Reads bearer tokens from HTTP requests and establishes the authenticated security context. */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    /** Resolves authentication failures into application responses. */
    private final HandlerExceptionResolver handlerExceptionResolver;

    /** Service used to parse and validate JWTs. */
    private final JwtService jwtService;

    /** Loads user details for the subject encoded in a JWT. */
    private final UserDetailsService userDetailsService;

    /**
     * Creates the filter with its token and user lookup services.
     *
     * @param jwtService service for reading and validating JWTs
     * @param userDetailsService service for loading authenticated users
     * @param handlerExceptionResolver resolver for authentication failures
     */
    public JwtAuthFilter(
            JwtService jwtService,
            UserDetailsService userDetailsService,
            HandlerExceptionResolver handlerExceptionResolver
    ) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.handlerExceptionResolver = handlerExceptionResolver;
    }

    /**
     * Authenticates a bearer token when present, then continues the servlet filter chain.
     * Requests without a bearer token continue unauthenticated for authorization rules to handle.
     *
     * @param request current HTTP request
     * @param response current HTTP response
     * @param filterChain remaining filters in the chain
     * @throws ServletException if a servlet error occurs while continuing the chain
     * @throws IOException if an I/O error occurs while continuing the chain
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            final String jwt = authHeader.substring(7);
            final String userEmail = jwtService.extractUsername(jwt);

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (userEmail != null && authentication == null) {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

                if (jwtService.isTokenValid(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }

            filterChain.doFilter(request, response);
        } catch (Exception exception) {
            handlerExceptionResolver.resolveException(request, response, null, exception);
        }
    }
}
