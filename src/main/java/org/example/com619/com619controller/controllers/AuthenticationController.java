package org.example.com619.com619controller.controllers;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.com619.com619controller.ValidationUtility;
import org.example.com619.com619controller.dto.dto.user.UserDetailDto;
import org.example.com619.com619controller.entity.*;
import org.example.com619.com619controller.exceptions.InvalidRegistrationException;
import org.example.com619.com619controller.repository.UsersRepository;
import org.example.com619.com619controller.security.JwtService;
import org.example.com619.com619controller.service.impl.UsersService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;

/** Handles account registration, login, and authenticated-user endpoints. */
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    /** Service used to create and sign tokens for authenticated users. */
    private final JwtService jwtService;
    /** Repository used to retrieve registered users. */
    private final UsersRepository usersRepository;
    /** Spring Security manager used to authenticate login credentials. */
    private final AuthenticationManager authenticationManager;
    /** Service used to register users and encode their passwords. */
    private final UsersService usersService;
    /** Registry used to record login timings and outcomes. */
    private final MeterRegistry meterRegistry;

    /**
     * Registers a new account using the supplied user details.
     *
     * @param usersRequestModel registration details
     * @return the registered user
     */
    @PostMapping("/signup")
    public ResponseEntity<UserDetailDto> register(@RequestBody UsersRequestModel usersRequestModel) {
        String maskedEmail = maskEmail(usersRequestModel.getEmailAddress());
        log.info("Signup attempt for {}", maskedEmail);

        if (!Boolean.TRUE.equals(usersRequestModel.getAgreedToPrivacyPolicy())) {
            log.warn("Signup rejected for {}: privacy policy not accepted", maskedEmail);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You must agree to the privacy policy to sign up");
        }
        if (!Boolean.TRUE.equals(usersRequestModel.getAgreedToTermsOfService())) {
            log.warn("Signup rejected for {}: terms of service not accepted", maskedEmail);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You must agree to the terms of service to sign up");
        }

        Users user = new Users();
        LocalDateTime agreedAt = LocalDateTime.now(ZoneId.of("UTC"));
        user.setPrivacyPolicyAcceptedAt(agreedAt);
        user.setTermsOfServiceAcceptedAt(agreedAt);
        // Names are optional: anything left out or blank is stored as null.
        user.setFirstName(optionalName(usersRequestModel.getFirstName()));
        user.setSurname(optionalName(usersRequestModel.getSurname()));
        user.setEmail(usersRequestModel.getEmailAddress());
        user.setPassword(usersRequestModel.getPassword());
        if (Boolean.FALSE.equals(ValidationUtility.validateEmail(user.getEmail()))) {
            log.warn("Signup rejected for {}: invalid email address", maskedEmail);
            throw new InvalidRegistrationException("Email address is invalid");
        }
        if (Boolean.FALSE.equals(ValidationUtility.validatePassword(user.getPassword()))) {
            log.warn("Signup rejected for {}: password does not meet requirements", maskedEmail);
            throw new InvalidRegistrationException("Password does not meet the requirements");
        }

        Users registeredUser;
        try {
            registeredUser = usersService.createUser(user);
        } catch (RuntimeException e) {
            log.error("Signup failed for {} while creating the user", maskedEmail, e);
            throw e;
        }
        log.info("Signup succeeded for {} (userId={})", maskedEmail, registeredUser.getId());
        return ResponseEntity.ok(UserDetailDto.from(registeredUser));
    }

    /**
     * Authenticates login credentials and returns a bearer token.
     *
     * @param usersLoginModel submitted email address and password
     * @return token and its configured lifetime
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticate(@RequestBody UsersLoginModel usersLoginModel) {

        return meterRegistry.timer("auth.login.duration")
                .record(() -> authenticateAndBuildResponse(usersLoginModel));
    }

    private ResponseEntity<LoginResponse> authenticateAndBuildResponse(UsersLoginModel usersLoginModel) {
        String maskedEmail = maskEmail(usersLoginModel.getEmailAddress());
        log.info("Login attempt for {}", maskedEmail);
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            usersLoginModel.getEmailAddress(),
                            usersLoginModel.getPassword()
                    )
            );
        } catch (AuthenticationException exception) {
            meterRegistry.counter("auth.login.failure.count").increment();
            // Expected for wrong credentials or locked accounts; GlobalExceptionHandler maps these to 401/403.
            log.warn("Login rejected for {}: {}", maskedEmail, exception.getClass().getSimpleName());
            throw exception;
        } catch (RuntimeException exception) {
            log.error("Login failed for {} during authentication", maskedEmail, exception);
            throw exception;
        }

        Users authenticatedUser = usersRepository.findByEmail(usersLoginModel.getEmailAddress())
                .orElseThrow(() -> {
                    log.error("Login failed for {}: authenticated but user not found in repository", maskedEmail);
                    return new IllegalStateException("Authenticated user no longer exists");
                });

        String jwtToken;
        try {
            jwtToken = jwtService.generateToken(authenticatedUser);
        } catch (RuntimeException e) {
            log.error("Login failed for {} (userId={}) while generating JWT",
                    maskedEmail, authenticatedUser.getId(), e);
            throw e;
        }
        log.info("Login succeeded for {} (userId={})", maskedEmail, authenticatedUser.getId());

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(jwtToken);
        loginResponse.setExpiresIn(jwtService.getExpirationTime());
        meterRegistry.counter("auth.login.success.count").increment();
        return ResponseEntity.ok(loginResponse);
    }

    private static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "***";
        }

        int atIndex = email.indexOf('@');
        if (atIndex <= 0 || atIndex == email.length() - 1) {
            return "***";
        }
        return "***@" + email.substring(atIndex + 1);
    }

    /**
     * Clears the authentication context for the current request.
     *
     * <p>This application uses stateless JWT authentication, so the client must also discard
     * its bearer token. Clearing the context here does not revoke an already issued JWT.</p>
     *
     * @return an empty successful response
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        log.info("Logout requested");
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    /**
     * Returns the currently authenticated user.
     *
     * @return current user details
     */
    @GetMapping("/me")
    public ResponseEntity<UserDetailDto> authenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication == null ? null : authentication.getPrincipal();

        if (!(principal instanceof Users currentUser)) {
            log.error("/me failed: expected a Users principal but got {}",
                    principal == null ? "null" : principal.getClass().getName());
            throw new IllegalStateException("Authenticated principal is not a Users instance");
        }
        log.debug("/me returning userId={}", currentUser.getId());

        return ResponseEntity.ok(UserDetailDto.from(currentUser));
    }

    /**
     * Returns the CSRF token associated with the current request.
     *
     * @param csrfToken CSRF token supplied by Spring Security
     * @return CSRF token response
     */
    @GetMapping("/csrf")
    public ResponseEntity<CsrfTokenResponse> csrf(CsrfToken csrfToken) {
        if (csrfToken == null) {
            log.error("/csrf failed: no CSRF token available on the request");
            throw new IllegalStateException("CSRF token is not available");
        }
        return ResponseEntity.ok(new CsrfTokenResponse(csrfToken.getToken()));
    }

    /**
     * Normalizes an optional name by trimming it and converting blank values to {@code null}.
     *
     * @param name supplied name, possibly {@code null} or blank
     * @return trimmed name or {@code null} when no name was supplied
     */
    private static String optionalName(String name) {
        return name == null || name.isBlank() ? null : name.trim();
    }

    /**
     * Masks an email address so full addresses are not written to the logs,
     * e.g. {@code jane.doe@example.com} becomes {@code j***@example.com}.
     *
     * @param email email address, possibly {@code null} or malformed
     * @return masked email suitable for logging
     */
    static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "<none>";
        }
        int at = email.indexOf('@');
        if (at <= 0) {
            return "***";
        }
        return email.charAt(0) + "***" + email.substring(at);
    }
}
