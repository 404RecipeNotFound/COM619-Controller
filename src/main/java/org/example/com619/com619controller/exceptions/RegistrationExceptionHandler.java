package org.example.com619.com619controller.exceptions;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static org.example.com619.com619controller.constants.ExceptionConstants.ERROR_NAME;
import static org.example.com619.com619controller.constants.ExceptionConstants.INVALID_REGISTRATION;

@RestControllerAdvice
public class RegistrationExceptionHandler {

    @ExceptionHandler(InvalidRegistrationException.class)
    public ProblemDetail handleInvalidRegistration(InvalidRegistrationException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatusCode.valueOf(400),
                exception.getMessage()
        );
        problem.setProperty(ERROR_NAME, INVALID_REGISTRATION);
        return problem;
    }
}
