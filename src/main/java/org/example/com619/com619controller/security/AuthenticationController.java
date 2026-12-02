package org.example.com619.com619controller.security;

import jakarta.servlet.http.HttpServletResponse;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.UsersRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/recipe")
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsersRepository usersRepository;

    public AuthenticationController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UsersRepository usersRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usersRepository = usersRepository;
    }

    @GetMapping("/csrf")
    public ResponseEntity<CsrfTokenResponse> csrf(CsrfToken csrfToken) {
        return ResponseEntity.ok(new CsrfTokenResponse(csrfToken.getToken()));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthenticatedUserResponse> currentUser(Authentication authentication) {
        Users user = usersRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Authenticated user no longer exists"));
        return ResponseEntity.ok(new AuthenticatedUserResponse(
                user.getUsername(), user.getEmail(), user.getProfileId()));
    }

    @PostMapping("/login")
    public ResponseEntity<Void> login(
            @RequestBody LoginRequest request,
            HttpServletResponse response) {
        if (request == null || request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            request.username(), request.password()));
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            response.addHeader(HttpHeaders.SET_COOKIE,
                    jwtService.createAuthCookie(jwtService.generateToken(userDetails)).toString());
            return ResponseEntity.noContent().build();
        } catch (BadCredentialsException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, jwtService.clearAuthCookie().toString());
        return ResponseEntity.noContent().build();
    }

    public record LoginRequest(String username, String password) {
    }

    public record CsrfTokenResponse(String token) {
    }

    public record AuthenticatedUserResponse(String username, String email, Integer profileId) {
    }
}
