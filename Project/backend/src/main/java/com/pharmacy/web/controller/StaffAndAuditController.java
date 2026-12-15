package com.pharmacy.web.controller;

import com.pharmacy.web.dto.CreateStaffRequest;
import com.pharmacy.web.service.PharmacyWebService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class StaffAndAuditController {

    private final PharmacyWebService pharmacyWebService;

    public StaffAndAuditController(PharmacyWebService pharmacyWebService) {
        this.pharmacyWebService = pharmacyWebService;
    }

    @GetMapping("/staff")
    public ResponseEntity<List<Map<String, Object>>> getAllStaff() {
        return ResponseEntity.ok(pharmacyWebService.getAllStaff());
    }

    @PostMapping("/staff")
    public ResponseEntity<Map<String, Object>> createStaff(@Valid @RequestBody CreateStaffRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pharmacyWebService.createStaff(request));
    }

    @PatchMapping("/staff/{username}/role")
    public ResponseEntity<Map<String, Object>> updateStaffRole(
            @PathVariable String username,
            @RequestParam("role") String role) {
        return ResponseEntity.ok(pharmacyWebService.updateStaffRole(username, role));
    }

    @PatchMapping("/staff/{username}/status")
    public ResponseEntity<Map<String, Object>> setStaffActive(
            @PathVariable String username,
            @RequestParam("active") boolean active) {
        return ResponseEntity.ok(pharmacyWebService.setStaffActive(username, active));
    }

    @GetMapping("/staff/{username}/activity")
    public ResponseEntity<List<Map<String, Object>>> getStaffActivity(@PathVariable String username) {
        return ResponseEntity.ok(pharmacyWebService.getStaffActivity(username));
    }

    @GetMapping("/audit")
    public ResponseEntity<List<Map<String, Object>>> getAllAuditLogs() {
        return ResponseEntity.ok(pharmacyWebService.getAllAuditLogs());
    }

    @GetMapping("/audit/paged")
    public ResponseEntity<Page<Map<String, Object>>> getAuditLogsPaged(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(pharmacyWebService.getAuditLogsPaged(page, size));
    }
}
