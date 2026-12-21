package com.day31.books;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class Day31OpenApiExportTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("1. Export /v3/api-docs to openapi.json and verify OpenAPI 3 structure")
    public void testExportAndValidateOpenApiJson() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi", startsWith("3.")))
                .andExpect(jsonPath("$.info.title").value("Books & Authors REST API"))
                .andExpect(jsonPath("$.paths['/api/books']").exists())
                .andExpect(jsonPath("$.paths['/api/books/{id}']").exists())
                .andExpect(jsonPath("$.paths['/api/authors/{id}/books']").exists())
                .andExpect(jsonPath("$.components.schemas.BookRequest").exists())
                .andExpect(jsonPath("$.components.schemas.ProblemDetail").exists())
                .andReturn();

        String rawJson = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        JsonNode root = objectMapper.readTree(rawJson);
        String prettyJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);

        Path exportPath = Path.of("openapi.json");
        Files.writeString(exportPath, prettyJson, StandardCharsets.UTF_8);

        assertTrue(Files.exists(exportPath));
        assertTrue(Files.size(exportPath) > 500);
    }

    @Test
    @DisplayName("2. Swagger UI HTML endpoint is accessible (302 redirect or 200 OK)")
    public void testSwaggerUiAvailable() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
    }
}
