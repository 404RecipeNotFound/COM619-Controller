package org.example.com619.com619controller.exceptions;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.web.server.ResponseStatusException;

import java.util.stream.Stream;

import static org.example.com619.com619controller.constants.ExceptionConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    static Stream<Arguments> exceptions() {
        return Stream.of(
                Arguments.of(new BadCredentialsException("bad"), 401, BAD_CREDENTIALS_MESSAGE),
                Arguments.of(new LockedException("locked"), 403, LOCKED_ACCOUNT_MESSAGE),
                Arguments.of(new AccessDeniedException("denied"), 403, ACCESS_DENIED_MESSAGE),
                Arguments.of(new SignatureException("signature"), 403, BAD_SIGNATURE_MESSAGE),
                Arguments.of(new ExpiredJwtException(null, null, "expired"), 403, EXPIRED_JWT_MESSAGE),
                Arguments.of(new IllegalStateException("boom"), 500, SERVER_ERROR_MESSAGE)
        );
    }

    @ParameterizedTest
    @MethodSource("exceptions")
    void mapsExceptionToStatusAndDescription(Exception exception, int status, String description) {
        ProblemDetail detail = handler.handleSecurityException(exception);

        assertEquals(status, detail.getStatus());
        assertEquals(exception.getMessage(), detail.getDetail());
        assertEquals(description, detail.getProperties().get(ERROR_NAME));
    }

    @Test
    void keepsTheStatusOfResponseStatusException() {
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment value is required");

        ProblemDetail detail = handler.handleSecurityException(exception);

        assertEquals(400, detail.getStatus());
        assertEquals("Comment value is required", detail.getDetail());
    }
}
