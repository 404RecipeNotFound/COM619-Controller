package org.example.com619.com619controller.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CsrfTokenResponseTest {

    @Test
    void testCsrfTokenResponse() {
        CsrfTokenResponse token = new CsrfTokenResponse("Token123");
        assertEquals("Token123", token.token());
        assertEquals(new CsrfTokenResponse("Token123"), token);
    }
}
