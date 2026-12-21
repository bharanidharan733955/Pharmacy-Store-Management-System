package com.day31.books.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI booksOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Books & Authors REST API")
                        .version("1.0.0")
                        .description("Day 31 Books API with JSON/XML content negotiation, PATCH partial updates, nested /authors/{id}/books, custom @ValidIsbn validation, and RFC 7807 ProblemDetail error responses.")
                        .contact(new Contact().name("Library API Team").email("api@library.local"))
                        .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8090").description("Local Development Server")
                ));
    }
}
