package org.example.com619.com619controller.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Prefixes every {@link RestController} with {@value #API_PREFIX}, so controllers
 * declare only their resource path (e.g. {@code @RequestMapping("/recipe")}).
 * Actuator and other non-controller endpoints are not affected.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    public static final String API_PREFIX = "/api/v1";

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix(API_PREFIX, HandlerTypePredicate.forAnnotation(RestController.class));
    }
}
