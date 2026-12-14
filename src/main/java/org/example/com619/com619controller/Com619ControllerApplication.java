package org.example.com619.com619controller;

import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;



/**
 * Class allowing for SpringBoot startup
 *
 * @author Daksh Sharma
 */
@Slf4j
@SpringBootApplication
@EnableEncryptableProperties
public class Com619ControllerApplication {

    /**
     * The entry point of application.
     *
     * @param args the input arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(Com619ControllerApplication.class, args);
        log.info("Application Started");
    }

}