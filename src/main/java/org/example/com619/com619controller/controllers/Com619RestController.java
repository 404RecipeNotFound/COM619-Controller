package org.example.com619.com619controller.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
/** Provides basic recipe service endpoints. */
@RestController
@RequestMapping("/recipe")
public class Com619RestController {

    /**
     * Reports that the service is accepting requests.
     *
     * @return an empty response with HTTP status 202 Accepted
     */
    @GetMapping("/up")
    public ResponseEntity<Void> status() {
        return ResponseEntity.accepted().build();
    }
}
