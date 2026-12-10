package org.example.com619.com619controller.entity;

/** Response containing the CSRF token issued for a client request.
 *
 * @param token the CSRF token value
 */
public record CsrfTokenResponse(String token) {
}
