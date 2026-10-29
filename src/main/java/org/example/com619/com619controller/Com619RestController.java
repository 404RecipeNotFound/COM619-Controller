package org.example.com619.com619controller;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.entity.UsersRequestModel;
import org.example.com619.com619controller.metrics.TestMetric;
import org.example.com619.com619controller.service.impl.UsersService;
import org.jasypt.encryption.StringEncryptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/recipe")
public class Com619RestController {


    private final UsersService usersService;
    private final TestMetric testMetric;

    public Com619RestController(TestMetric testMetric, UsersService usersService ) {
        this.testMetric = testMetric;
        this.usersService = usersService;
    }

    @GetMapping("/test")
    public String test(){
        testMetric.handleMessage();
        return "test";
    }

    @GetMapping("/up")
    public HttpStatus status(){
        return HttpStatus.ACCEPTED;
    }

    @PostMapping("/signup")
    public ResponseEntity<String> signUp(@RequestBody UsersRequestModel user){
        boolean validEmail = ValidationUtility.validateEmail(user.getEmailAddress());
        if (!validEmail){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        boolean isUniqueUsername = usersService.validUniqueUser(user.getUsername());

        if (!isUniqueUsername) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        boolean validPassword = ValidationUtility.validatePassword(user.getPassword());
        if (!validPassword){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        Users validatedUser = new Users();
        validatedUser.setUsername(user.getUsername());
        validatedUser.setPassword(user.getPassword());
        validatedUser.setEmail(user.getEmailAddress());

        usersService.createUser(validatedUser);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
