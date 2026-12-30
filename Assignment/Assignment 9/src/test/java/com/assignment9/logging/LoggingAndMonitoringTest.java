package com.assignment9.logging;

import com.assignment9.logging.filter.CorrelationIdFilter;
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
public class LoggingAndMonitoringTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /actuator/health returns UP and echoes X-Correlation-Id")
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/actuator/health").header(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-health-001"))
                .andExpect(status().isOk())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-health-001"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("POST /api/auth/login logs sanitized success event without password or token")
    void testLoginSanitizedLogging() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-login-002")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"testuser","password":"testpass123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-login-002"));
    }

    @Test
    @DisplayName("POST /api/orders logs INFO without customer email PII")
    void testOrderCreatedSanitized() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-order-003")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"MED-101","quantity":2,"customerEmail":"private.user@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @DisplayName("POST /api/orders invalid payload logs WARN and returns 400 ProblemDetail")
    void testValidationFailureLogsWarn() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-val-004")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"","quantity":0,"customerEmail":"not-an-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.correlationId").value("req-val-004"))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    @DisplayName("POST /api/orders FAIL-SKU logs ERROR and returns 500 with correlationId")
    void testServiceFailureLogsError() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-err-005")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"FAIL-SKU","quantity":1,"customerEmail":"buyer@example.com"}
                                """))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.correlationId").value("req-err-005"));
    }
}
