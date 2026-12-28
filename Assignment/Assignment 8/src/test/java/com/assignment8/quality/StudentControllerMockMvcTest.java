package com.assignment8.quality;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class StudentControllerMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("MockMvc: GET /api/students/1/grade returns DISTINCTION (200 OK)")
    public void testGetGradeEndpoint() throws Exception {
        mockMvc.perform(get("/api/students/1/grade"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Aarav Sharma"))
                .andExpect(jsonPath("$.grade").value("DISTINCTION"))
                .andExpect(jsonPath("$.passing").value(true));
    }

    @Test
    @DisplayName("MockMvc: GET /api/students/999/grade returns 404 ProblemDetail")
    public void testGetGradeNotFound() throws Exception {
        mockMvc.perform(get("/api/students/999/grade"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Student Not Found"));
    }

    @Test
    @DisplayName("MockMvc: POST /api/students creates student (201 Created) and rejects invalid marks (400)")
    public void testRegisterStudentEndpointAndValidation() throws Exception {
        String validJson = "{\"name\":\"Kiran\",\"email\":\"kiran@college.edu\",\"marks\":74}";
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Kiran"));

        String invalidJson = "{\"name\":\"Kiran\",\"email\":\"bad\",\"marks\":150}";
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }
}
