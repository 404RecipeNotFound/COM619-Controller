package org.example.com619.com619controller.config;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.DefaultCorsProcessor;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * In production the backend serves plain HTTP behind a proxy that handles HTTPS, so Spring sees every browser
 * request that sends an Origin header (any POST, PUT, PATCH or DELETE) as cross-origin, and checks its method here.
 */
class SecurityConfigCorsTest {

    private static final String PRODUCTION = "https://404-recipe-not-found.spudsstuff.uk";

    private final CorsConfiguration config = new SecurityConfig(null, null)
            .corsConfigurationSource()
            .getCorsConfiguration(new MockHttpServletRequest());

    // Pinning a comment is a PATCH. Deleting a recipe, photo, comment or account is a DELETE.
    @ParameterizedTest
    @ValueSource(strings = {"GET", "POST", "PUT", "PATCH", "DELETE"})
    void productionSiteCanUseEveryMethodTheFrontendSends(String method) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest(method, "/api/v1/recipe/any");
        request.setScheme("http");
        request.setServerName("com619-controller");
        request.setServerPort(8080);
        request.addHeader("Origin", PRODUCTION);
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = new DefaultCorsProcessor().processRequest(config, request, response);

        assertThat(allowed).isTrue();
        assertThat(response.getStatus()).isEqualTo(200);
    }

    // The frontend sends the CSRF token on every write, so a real preflight must be allowed to ask for it.
    @ParameterizedTest
    @ValueSource(strings = {"PATCH", "DELETE"})
    void preflightAllowsTheHeadersTheFrontendSends(String method) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/v1/recipe/any");
        request.addHeader("Origin", PRODUCTION);
        request.addHeader("Access-Control-Request-Method", method);
        request.addHeader("Access-Control-Request-Headers", "authorization, content-type, x-csrf-token");
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = new DefaultCorsProcessor().processRequest(config, request, response);

        assertThat(allowed).isTrue();
        assertThat(response.getHeader("Access-Control-Allow-Methods")).contains(method);
    }
}
