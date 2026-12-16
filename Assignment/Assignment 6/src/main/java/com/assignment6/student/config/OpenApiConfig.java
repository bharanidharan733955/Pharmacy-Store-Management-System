package com.assignment6.student.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI studentManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Student Record Management REST API")
                        .version("1.0.0")
                        .description("Assignment 6: Layered Spring Boot REST service with Bean Validation, @RestControllerAdvice error handling, and OpenAPI documentation.")
                        .contact(new Contact().name("Student Management API")));
    }
}
