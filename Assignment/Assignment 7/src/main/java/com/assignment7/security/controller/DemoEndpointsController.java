package com.assignment7.security.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class DemoEndpointsController {

    // PUBLIC endpoint
    @GetMapping("/public/info")
    public Map<String, Object> publicInfo() {
        return Map.of(
                "service", "Assignment 7 JWT Security Demo",
                "access", "PUBLIC",
                "loginEndpoint", "POST /api/auth/login"
        );
    }

    // PROTECTED endpoint (STUDENT or ADMIN)
    @GetMapping("/student/profile")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public Map<String, Object> studentProfile(Authentication auth) {
        return Map.of(
                "username", auth.getName(),
                "access", "STUDENT or ADMIN",
                "message", "Welcome to the protected student profile endpoint."
        );
    }

    // PROTECTED endpoint (ADMIN only)
    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> adminDashboard(Authentication auth) {
        return Map.of(
                "username", auth.getName(),
                "access", "ADMIN ONLY",
                "message", "Welcome to the protected admin dashboard."
        );
    }
}
