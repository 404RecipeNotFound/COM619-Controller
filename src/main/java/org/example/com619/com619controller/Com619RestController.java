package org.example.com619.com619controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/recipe")
public class Com619RestController {

    @Autowired
    private TestMetric testMetric;

    @GetMapping("/test")
    public String test(){
        testMetric.handleMessage();
        return "test";
    }

    @GetMapping("/up")
    public HttpStatus status(){
        return HttpStatus.ACCEPTED;
    }
}
