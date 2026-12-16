package com.assignment6.student;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("1. POST -> GET -> PUT -> PATCH -> DELETE full CRUD lifecycle works")
    public void testFullCrudLifecycle() throws Exception {
        String createJson = """
                {
                  "name": "Aarav Sharma",
                  "email": "aarav@college.edu",
                  "department": "Computer Science",
                  "semester": 5,
                  "gpa": 8.75
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Aarav Sharma"))
                .andExpect(jsonPath("$.active").value(true))
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long studentId = createdNode.get("id").asLong();

        // GET all & by ID
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + studentId + ")].name", hasItem("Aarav Sharma")));

        mockMvc.perform(get("/api/students/{id}", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("aarav@college.edu"));

        // PUT full replacement
        String putJson = """
                {
                  "name": "Aarav Sharma",
                  "email": "aarav@college.edu",
                  "department": "Data Science",
                  "semester": 6,
                  "gpa": 9.10,
                  "active": true
                }
                """;
        mockMvc.perform(put("/api/students/{id}", studentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("Data Science"))
                .andExpect(jsonPath("$.semester").value(6));

        // PATCH partial update
        String patchJson = """
                {
                  "gpa": 9.45,
                  "active": false
                }
                """;
        mockMvc.perform(patch("/api/students/{id}", studentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gpa").value(9.45))
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.department").value("Data Science"));

        // DELETE
        mockMvc.perform(delete("/api/students/{id}", studentId))
                .andExpect(status().isNoContent());

        // Verify 404 after delete
        mockMvc.perform(get("/api/students/{id}", studentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("2. Bean Validation returns 400 Bad Request with field errors")
    public void testBeanValidationErrorHandling() throws Exception {
        String invalidJson = """
                {
                  "name": "",
                  "email": "not-an-email",
                  "department": "CS",
                  "semester": 12,
                  "gpa": 15.0
                }
                """;

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.semester").exists())
                .andExpect(jsonPath("$.validationErrors.gpa").exists());
    }

    @Test
    @DisplayName("3. Duplicate email returns 409 Conflict via @ControllerAdvice")
    public void testDuplicateEmailReturnsConflict() throws Exception {
        String studentJson = """
                {
                  "name": "Priya Nair",
                  "email": "priya@college.edu",
                  "department": "IT",
                  "semester": 4,
                  "gpa": 8.90
                }
                """;

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message", containsString("priya@college.edu")));
    }

    @Test
    @DisplayName("4. OpenAPI v3 specification endpoint is exposed and documents /api/students")
    public void testOpenApiDocsAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Student Record Management REST API"))
                .andExpect(jsonPath("$.paths['/api/students']").exists())
                .andExpect(jsonPath("$.paths['/api/students/{id}']").exists());
    }
}
