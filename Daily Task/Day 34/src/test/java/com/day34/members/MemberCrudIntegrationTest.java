package com.day34.members;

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
public class MemberCrudIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("1. Full REST CRUD cycle: POST 201+Location -> GET 200 -> PUT 200 -> DELETE 204 -> GET 404")
    public void testFullRestCrudLifecycle() throws Exception {
        String createJson = """
                {
                  "name": "Ananya Rao",
                  "email": "ananya@library.local",
                  "membershipType": "STUDENT",
                  "age": 21,
                  "active": true
                }
                """;
        MvcResult createRes = mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/members/\\d+")))
                .andExpect(jsonPath("$.membershipType").value("STUDENT"))
                .andReturn();

        long id = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/members/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ananya Rao"));

        String updateJson = """
                {
                  "name": "Ananya Rao",
                  "email": "ananya@library.local",
                  "membershipType": "FACULTY",
                  "age": 22,
                  "active": true
                }
                """;
        mockMvc.perform(put("/api/members/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.membershipType").value("FACULTY"));

        mockMvc.perform(delete("/api/members/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/members/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Member Not Found"));
    }

    @Test
    @DisplayName("2. Validation returns 400 ProblemDetail with field errors list")
    public void testValidationErrorsReturnProblemDetail() throws Exception {
        String invalidJson = """
                {
                  "name": "",
                  "email": "bad-email",
                  "membershipType": "VIP",
                  "age": 2
                }
                """;
        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[*].field", hasItems("name", "email", "membershipType", "age")));
    }

    @Test
    @DisplayName("3. Duplicate email returns 409 Conflict ProblemDetail")
    public void testDuplicateEmailReturnsConflict() throws Exception {
        String json = """
                {
                  "name": "Karthik M",
                  "email": "karthik@library.local",
                  "membershipType": "PUBLIC",
                  "age": 30
                }
                """;
        mockMvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Email"));
    }
}
