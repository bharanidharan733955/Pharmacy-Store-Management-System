package com.pharmacy.web;

import com.pharmacy.web.security.CorrelationIdFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
public class MonitoringAndLoggingTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /actuator/health is public, returns UP, and echoes X-Correlation-Id")
    void testActuatorHealthPublicAndCorrelationHeader() throws Exception {
        mockMvc.perform(get("/actuator/health").header(CorrelationIdFilter.CORRELATION_ID_HEADER, "test-corr-123"))
                .andExpect(status().isOk())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, "test-corr-123"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("GET /actuator/info is public and returns application metadata")
    void testActuatorInfoPublic() throws Exception {
        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.app.name").value("Pharmacy Store Management System"));
    }

    @Test
    @DisplayName("GET /actuator/metrics requires ADMIN authentication")
    void testActuatorMetricsRequiresAuth() throws Exception {
        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /actuator/metrics returns 200 OK for ADMIN with details on health")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testActuatorMetricsAndHealthDetailsForAdmin() throws Exception {
        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isArray());

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.pharmacy.status").value("UP"));
    }
}
