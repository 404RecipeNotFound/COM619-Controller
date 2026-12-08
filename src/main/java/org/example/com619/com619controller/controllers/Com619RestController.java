package org.example.com619.com619controller.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/recipe")
public class Com619RestController {

    @GetMapping("/up")
    public ResponseEntity<Void> status() {
        return ResponseEntity.accepted().build();
    }
}
