package org.example.com619.com619controller;

import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/recipe")
public class Com619RestController {

    @Autowired
    private TestMetric testMetric;

    private final UsersService usersService;

    public Com619RestController(UsersService usersService) {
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
    public Users signUp(@RequestBody Users user){

        return usersService.createUser(user);

    }
}
