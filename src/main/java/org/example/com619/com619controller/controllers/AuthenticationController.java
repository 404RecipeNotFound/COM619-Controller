package org.example.com619.com619controller.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.com619.com619controller.dto.dto.user.UserDetailDto;
import org.example.com619.com619controller.entity.*;
import org.example.com619.com619controller.repository.UsersRepository;
import org.example.com619.com619controller.security.JwtService;
import org.example.com619.com619controller.service.impl.UsersService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private final JwtService jwtService;
    private final UsersRepository usersRepository;
    private final AuthenticationManager authenticationManager;
    private final UsersService usersService;

    @PostMapping("/signup")
    public ResponseEntity<UserDetailDto> register(@RequestBody UsersRequestModel usersRequestModel) {
        if (!Boolean.TRUE.equals(usersRequestModel.getAgreedToPrivacyPolicy())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You must agree to the privacy policy to sign up");
        }
        if (!Boolean.TRUE.equals(usersRequestModel.getAgreedToTermsOfService())) {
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

        Users registeredUser = usersService.createUser(user);
        return ResponseEntity.ok(UserDetailDto.from(registeredUser));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticate(@RequestBody UsersLoginModel usersLoginModel) {
        log.info("/login hit");
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        usersLoginModel.getEmailAddress(),
                        usersLoginModel.getPassword()
                )
        );

        Users authenticatedUser =  usersRepository.findByEmail(usersLoginModel.getEmailAddress())
                .orElseThrow(() -> new IllegalStateException("Authenticated user no longer exists")
                );

        String jwtToken = jwtService.generateToken(authenticatedUser);

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(jwtToken);
        loginResponse.setExpiresIn(jwtService.getExpirationTime());
        return ResponseEntity.ok(loginResponse);
    }

    @GetMapping("/me")
    public ResponseEntity<UserDetailDto> authenticatedUser() {
        log.info("/me hit");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        Users currentUser = (Users) authentication.getPrincipal();

        return ResponseEntity.ok(UserDetailDto.from(currentUser));
    }

    @GetMapping("/csrf")
    public ResponseEntity<CsrfTokenResponse> csrf(CsrfToken csrfToken) {
        return ResponseEntity.ok(new CsrfTokenResponse(csrfToken.getToken()));
    }

    private static String optionalName(String name) {
        return name == null || name.isBlank() ? null : name.trim();
    }
}
