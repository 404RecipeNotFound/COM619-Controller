package org.example.com619.com619controller.controller;

import lombok.RequiredArgsConstructor;
import org.example.com619.com619controller.Com619ControllerApplication;
import org.example.com619.com619controller.entity.LoginResponse;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.entity.UsersLoginModel;
import org.example.com619.com619controller.entity.UsersRequestModel;
import org.example.com619.com619controller.repository.UsersRepository;
import org.example.com619.com619controller.security.JwtService;
import org.example.com619.com619controller.security.UserInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
public class AuthenticationController {

    static final Logger logger =
            LoggerFactory.getLogger(Com619ControllerApplication.class);
    private final JwtService jwtService;
    private final UsersRepository usersRepository;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/signup")
    public ResponseEntity<Users> register(@RequestBody UsersRequestModel usersRequestModel) {
        Users user = new Users();
        user.setFirstName(usersRequestModel.getFirstName());
        user.setSurname(usersRequestModel.getSurname());
        user.setEmail(usersRequestModel.getEmailAddress());
        user.setPassword(usersRequestModel.getPassword());

        Users registeredUser = usersRepository.save(user);
        return ResponseEntity.ok(registeredUser);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticate(@RequestBody UsersLoginModel usersLoginModel) {

        logger.info("/login hit");
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        usersLoginModel.getEmailAddress(),
                        usersLoginModel.getPassword()
                )
        );

        Users authenticatedUser =  usersRepository.findByEmail(usersLoginModel.getEmailAddress())
                .orElseThrow(
                );

        String jwtToken = jwtService.generateToken(authenticatedUser);

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(jwtToken);
        loginResponse.setExpiresIn(jwtService.getExpirationTime());

        return ResponseEntity.ok(loginResponse);
    }

    @GetMapping("/me")
    public ResponseEntity<Users> authenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        Users currentUser = (Users) authentication.getPrincipal();

        return ResponseEntity.ok(currentUser);
    }
}
