package org.example.com619.com619controller;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.entity.UsersRequestModel;
import org.example.com619.com619controller.metrics.TestMetric;
import org.example.com619.com619controller.service.impl.UsersService;
import org.jasypt.encryption.StringEncryptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/recipe")
public class Com619RestController {


    private final TestMetric testMetric;

    private final UsersService usersService;

    private final StringEncryptor stringEncryptor;

    public Com619RestController(UsersService usersService, TestMetric testMetric, StringEncryptor stringEncryptor) {
        this.usersService = usersService;
        this.testMetric = testMetric;
        this.stringEncryptor = stringEncryptor;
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
    public Users signUp(@RequestBody UsersRequestModel user){

        Users signupUser = new Users();
        signupUser.setUsername(user.getUsername());
        signupUser.setPassword(stringEncryptor.encrypt(user.getPassword()));
        return usersService.createUser(signupUser);

    }
}
