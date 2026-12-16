package com.pharmacy.web.controller;

import com.pharmacy.core.model.Medicine;
import com.pharmacy.web.dto.CreateMedicineRequest;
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
@RequestMapping("/api/medicines")
public class MedicineController {

    private final PharmacyWebService pharmacyWebService;

    public MedicineController(PharmacyWebService pharmacyWebService) {
        this.pharmacyWebService = pharmacyWebService;
    }

    @GetMapping
    public ResponseEntity<List<Medicine>> getAllMedicines() {
        return ResponseEntity.ok(pharmacyWebService.getAllMedicines());
    }

    @GetMapping("/catalog")
    public ResponseEntity<List<Map<String, Object>>> getMedicineCatalog(
            @RequestParam(name = "includeInactive", defaultValue = "false") boolean includeInactive) {
        return ResponseEntity.ok(pharmacyWebService.getMedicineCatalog(includeInactive));
    }

    @GetMapping("/catalog/paged")
    public ResponseEntity<Page<Map<String, Object>>> getMedicineCatalogPaged(
            @RequestParam(name = "includeInactive", defaultValue = "false") boolean includeInactive,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(pharmacyWebService.getMedicineCatalogPaged(includeInactive, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Medicine> getMedicineById(@PathVariable String id) {
        return ResponseEntity.ok(pharmacyWebService.getMedicineById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<Medicine> addMedicine(@Valid @RequestBody CreateMedicineRequest request) {
        Medicine created = pharmacyWebService.addMedicine(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<Map<String, Object>> updateMedicine(
            @PathVariable String id,
            @Valid @RequestBody CreateMedicineRequest request) {
        return ResponseEntity.ok(pharmacyWebService.updateMedicine(id, request));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deactivateMedicine(@PathVariable String id) {
        return ResponseEntity.ok(pharmacyWebService.setMedicineActive(id, false));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> activateMedicine(@PathVariable String id) {
        return ResponseEntity.ok(pharmacyWebService.setMedicineActive(id, true));
    }

    @PatchMapping("/{id}/profit-percentage")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateMedicineProfitPercentage(
            @PathVariable String id,
            @RequestParam(name = "profitPercentage") double profitPercentage) {
        return ResponseEntity.ok(pharmacyWebService.updateMedicineProfitPercentage(id, profitPercentage));
    }
}
