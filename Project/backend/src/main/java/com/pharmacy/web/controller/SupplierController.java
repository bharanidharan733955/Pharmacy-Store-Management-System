package com.pharmacy.web.controller;

import com.pharmacy.core.model.Supplier;
import com.pharmacy.web.dto.CreateSupplierRequest;
import com.pharmacy.web.service.PharmacyWebService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final PharmacyWebService pharmacyWebService;

    public SupplierController(PharmacyWebService pharmacyWebService) {
        this.pharmacyWebService = pharmacyWebService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<Supplier>> getAllSuppliers() {
        return ResponseEntity.ok(pharmacyWebService.getAllSuppliers());
    }

    @GetMapping("/directory")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<Map<String, Object>>> getSupplierDirectory(
            @RequestParam(name = "includeInactive", defaultValue = "false") boolean includeInactive) {
        return ResponseEntity.ok(pharmacyWebService.getSupplierDirectory(includeInactive));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<Supplier> getSupplierById(@PathVariable String id) {
        return ResponseEntity.ok(pharmacyWebService.getSupplierById(id));
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getSupplierHistory(@PathVariable String id) {
        return ResponseEntity.ok(pharmacyWebService.getSupplierHistory(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Supplier> addSupplier(@Valid @RequestBody CreateSupplierRequest request) {
        Supplier created = pharmacyWebService.addSupplier(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateSupplier(
            @PathVariable String id,
            @Valid @RequestBody CreateSupplierRequest request) {
        return ResponseEntity.ok(pharmacyWebService.updateSupplier(id, request));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deactivateSupplier(@PathVariable String id) {
        return ResponseEntity.ok(pharmacyWebService.setSupplierActive(id, false));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> activateSupplier(@PathVariable String id) {
        return ResponseEntity.ok(pharmacyWebService.setSupplierActive(id, true));
    }
}
