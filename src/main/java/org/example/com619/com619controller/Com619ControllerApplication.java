package org.example.com619.com619controller;

import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;



/**
 * Class allowing for SpringBoot startup
 *
 * @author Daksh Sharma
 */
@SpringBootApplication
@EnableEncryptableProperties
public class Com619ControllerApplication {

    static final Logger logger =
            LoggerFactory.getLogger(Com619ControllerApplication.class);

    /**
     * The entry point of application.
     *
     * @param args the input arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(Com619ControllerApplication.class, args);
        logger.info("Application Started");
    }

}