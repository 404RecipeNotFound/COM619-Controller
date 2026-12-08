package org.example.com619.com619controller.controller;

import org.example.com619.com619controller.service.impl.UsersService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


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
