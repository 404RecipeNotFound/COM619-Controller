package org.example.com619.com619controller.config;

import org.example.com619.com619controller.controllers.SpaPageController;
import org.example.com619.com619controller.security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuration setup related to Springboot Security
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final AuthenticationProvider authenticationProvider;
    private final JwtAuthFilter jwtAuthenticationFilter;

    /**
     * Creates the security configuration with the application's authentication components.
     *
     * @param jwtAuthenticationFilter filter that authenticates requests using JWTs
     * @param authenticationProvider provider used to authenticate user credentials
     */
    public SecurityConfig(
            JwtAuthFilter jwtAuthenticationFilter,
            AuthenticationProvider authenticationProvider
    ) {
        this.authenticationProvider = authenticationProvider;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * Builds the HTTP security filter chain, including public routes and protected endpoints.
     *
     * @param http Spring Security HTTP configuration
     * @return the configured security filter chain
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http){
        http
                .cors(Customizer.withDefaults())
                .csrf(Customizer.withDefaults())

                // Configure endpoint authorization
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers(
                                "/", "/index.html", "/favicon.ico", "/manifest.json",
                                "/assets/**", "/static/**", "/css/**", "/js/**", "/images/**",
                                "/api/v1/auth/signup", "/api/v1/auth/login", "/api/v1/auth/csrf",
                                "/api/v1/recipe/up", "/api/v1/guest/**", "/api/v1/policies/**"
                        ).permitAll()
                        // The Vue app's pages, which SpaPageController forwards to index.html
                        .requestMatchers(HttpMethod.GET, SpaPageController.pagePaths()).permitAll()
                        // Role-based endpoints
                        .requestMatchers("/auth/user/**").hasAuthority("ROLE_USER")
                        .requestMatchers("/auth/admin/**").hasAuthority("ROLE_ADMIN")

                        // All other endpoints require authentication
                        .anyRequest().authenticated()
                )

                // Stateless session (required for JWT)
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Set custom authentication provider
                .authenticationProvider(authenticationProvider)

                // Add JWT filter before Spring Security's default filter
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Creates the CORS policy for browser requests to the application.
     *
     * @return CORS settings allowing the configured frontend origin, methods, and headers
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
                "http://localhost:8005",
                "https://404-recipe-not-found.spudsstuff.uk"
        ));
        // Behind the HTTPS proxy Spring sees every browser write as cross-origin, so every method the frontend
        // uses has to be here. Without PATCH and DELETE, pinning and deleting fail with a 403.
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-CSRF-TOKEN"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**",configuration);

        return source;
    }
}
