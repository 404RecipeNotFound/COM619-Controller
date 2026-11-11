package org.example.com619.com619controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "app.jwt.expiration-minutes=15",
        "app.jwt.cookie-secure=false"
})
class Com619RestControllerApplicationTests {

    @Test
    void contextLoads() {
    }

}
