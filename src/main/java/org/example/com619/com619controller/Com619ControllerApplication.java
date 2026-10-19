package org.example.com619.com619controller;

import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableEncryptableProperties
public class Com619ControllerApplication {

    public static void main(String[] args) {

        final Logger logger =
                LoggerFactory.getLogger(Com619ControllerApplication.class);

        SpringApplication.run(Com619ControllerApplication.class, args);
        logger.info("Application started");
    }

}
