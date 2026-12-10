package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.config.AppConfig;
import org.example.com619.com619controller.config.SecurityConfig;
import org.example.com619.com619controller.repository.UsersRepository;
import org.example.com619.com619controller.security.JwtAuthFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(Com619RestController.class)
@Import({AppConfig.class, SecurityConfig.class})
@AutoConfigureMockMvc(addFilters = false)
public class Com619RestControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private JwtAuthFilter jwtAuthFilter;

    @MockitoBean
    private UsersRepository usersRepository;


    @Test
    void testWithMockMvc() throws Exception {
        mvc.perform(get("/api/v1/recipe/up"))
                .andExpect(status().isAccepted());

}

}
