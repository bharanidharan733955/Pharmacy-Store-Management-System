package com.assignment9.logging.controller;

import com.assignment9.logging.dto.LoginRequest;
import com.assignment9.logging.dto.OrderRequest;
import com.assignment9.logging.service.OrderService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class DemoController {

    private static final Logger log = LoggerFactory.getLogger(DemoController.class);

    private final OrderService orderService;

    public DemoController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        // Test-only credential check; never log passwords or generated tokens
        boolean authenticated = "testuser".equals(request.username()) && "testpass123".equals(request.password());
        if (!authenticated) {
            log.warn("event=auth_login_failed username={}", request.username());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
        }

        String fakeToken = "redacted-jwt-demo-token";
        log.info("event=auth_login_success username={}", request.username());
        return ResponseEntity.ok(Map.of(
                "username", request.username(),
                "token", fakeToken
        ));
    }

    @PostMapping("/orders")
    public ResponseEntity<Map<String, Object>> createOrder(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request));
    }
}
