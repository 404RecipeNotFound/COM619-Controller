package org.example.com619.com619controller.exceptions;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static org.example.com619.com619controller.constants.ExceptionConstants.*;

/**
 * Turns exceptions into error responses.
 *
 * <p>Exception messages and stack traces are written to the logs only. Responses carry fixed,
 * client-safe messages, so internal details (SQL errors, class names, token contents) never
 * reach the client. The one exception is a 4xx {@link ErrorResponse} such as
 * {@code ResponseStatusException}, whose message is written by us for the client.</p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleSecurityException(Exception exception, HttpServletRequest request) {
        // Keep the status of ResponseStatusException (and other ErrorResponse types) instead of turning it into a 500.
        // Their 4xx messages are written for the client; a 5xx one is treated like any other server error.
        if (exception instanceof ErrorResponse errorResponse && !errorResponse.getStatusCode().is5xxServerError()) {
            return errorResponse.getBody();
        }

        if (exception instanceof BadCredentialsException) {
            return clientError(401, BAD_CREDENTIALS_MESSAGE, exception, request);
        }
        if (exception instanceof AccountStatusException) {
            return clientError(403, LOCKED_ACCOUNT_MESSAGE, exception, request);
        }
        if (exception instanceof AccessDeniedException) {
            return clientError(403, ACCESS_DENIED_MESSAGE, exception, request);
        }
        if (exception instanceof SignatureException) {
            return clientError(403, BAD_SIGNATURE_MESSAGE, exception, request);
        }
        if (exception instanceof ExpiredJwtException) {
            return clientError(403, EXPIRED_JWT_MESSAGE, exception, request);
        }

        // Unhandled exception: log the full stack trace so production 500s can be traced,
        // but send the client only a generic message.
        log.error("Unhandled exception on {} {}", request.getMethod(), request.getRequestURI(), exception);
        ProblemDetail errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(500), SERVER_ERROR_MESSAGE);
        errorDetail.setProperty(ERROR_NAME, SERVER_ERROR_MESSAGE);
        return errorDetail;
    }

    /**
     * Builds a client-error response with a fixed message, logging the original exception message.
     *
     * @param status HTTP status to return
     * @param message fixed, client-safe message
     * @param exception exception being handled, logged but not returned
     * @param request current request, used for log context
     * @return the problem detail sent to the client
     */
    private static ProblemDetail clientError(int status, String message, Exception exception, HttpServletRequest request) {
        log.debug("{} on {} {}: {}", exception.getClass().getSimpleName(),
                request.getMethod(), request.getRequestURI(), exception.getMessage());
        ProblemDetail errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(status), message);
        errorDetail.setProperty(ERROR_NAME, message);
        return errorDetail;
    }
}
