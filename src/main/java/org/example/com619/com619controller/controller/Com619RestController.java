package org.example.com619.com619controller.controller;

import org.example.com619.com619controller.ValidationUtility;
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
}
