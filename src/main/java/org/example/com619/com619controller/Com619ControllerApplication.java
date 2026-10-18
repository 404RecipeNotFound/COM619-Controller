package org.example.com619.com619controller;

import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableEncryptableProperties
public class Com619ControllerApplication {

    public static void main(String[] args) {
        SpringApplication.run(Com619ControllerApplication.class, args);
    }

}
