package org.example.com619.com619controller;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.entity.UsersRequestModel;
import org.example.com619.com619controller.service.impl.UsersService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;
import org.example.com619.com619controller.entity.CsrfTokenResponse;
import org.springframework.security.web.csrf.CsrfToken;


@RestController
@RequestMapping("/recipe")
public class Com619RestController {


    private final UsersService usersService;
    public Com619RestController(UsersService usersService ) {
        this.usersService = usersService;
    }


    @GetMapping("/up")
    public HttpStatus status(){
        return HttpStatus.ACCEPTED;
    }

    @PostMapping("/signup")
    public ResponseEntity<String> signUp(@RequestBody UsersRequestModel user){
        if (user == null || user.getUsername() == null || user.getUsername().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        boolean validEmail = ValidationUtility.validateEmail(user.getEmailAddress());
        if (!validEmail){
            return ResponseEntity.badRequest().build();
        }
        boolean validPassword = ValidationUtility.validatePassword(user.getPassword());
        if (!validPassword){
            return ResponseEntity.badRequest().build();
        }
        if (!usersService.validUniqueUser(user.getUsername())
                || !usersService.validUniqueEmail(user.getEmailAddress())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        Users validatedUser = new Users();
        //validatedUser.setUsername(user.getUsername());
        validatedUser.setPassword(user.getPassword());
        validatedUser.setEmail(user.getEmailAddress());

        try {
            usersService.createUser(validatedUser);
        } catch (DataIntegrityViolationException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("/csrf")
    public ResponseEntity<CsrfTokenResponse> csrf(CsrfToken csrfToken) {
        return ResponseEntity.ok(new CsrfTokenResponse(csrfToken.getToken()));
    }
}
