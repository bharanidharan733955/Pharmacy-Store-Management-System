package com.pharmacy.web.controller;

import com.pharmacy.core.model.Invoice;
import com.pharmacy.web.dto.CartInvoiceRequest;
import com.pharmacy.web.dto.CreateInvoiceRequest;
import com.pharmacy.web.dto.PartialRefundRequest;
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
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final PharmacyWebService pharmacyWebService;

    public InvoiceController(PharmacyWebService pharmacyWebService) {
        this.pharmacyWebService = pharmacyWebService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CASHIER', 'PHARMACIST', 'ADMIN')")
    public ResponseEntity<List<Invoice>> getAllInvoices() {
        return ResponseEntity.ok(pharmacyWebService.getAllInvoices());
    }

    @GetMapping("/details")
    @PreAuthorize("hasAnyRole('CASHIER', 'PHARMACIST', 'ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAllInvoiceDetails() {
        return ResponseEntity.ok(pharmacyWebService.getAllInvoiceDetails());
    }

    @GetMapping("/paged")
    @PreAuthorize("hasAnyRole('CASHIER', 'PHARMACIST', 'ADMIN')")
    public ResponseEntity<Page<Map<String, Object>>> getInvoicesPaged(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(pharmacyWebService.getInvoiceDetailsPaged(page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CASHIER', 'PHARMACIST', 'ADMIN')")
    public ResponseEntity<Invoice> getInvoiceById(@PathVariable String id) {
        return ResponseEntity.ok(pharmacyWebService.getInvoiceById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CASHIER', 'PHARMACIST', 'ADMIN')")
    public ResponseEntity<Invoice> createInvoice(@Valid @RequestBody CreateInvoiceRequest request) {
        Invoice invoice = pharmacyWebService.createInvoice(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(invoice);
    }

    @PostMapping("/cart")
    @PreAuthorize("hasAnyRole('CASHIER', 'PHARMACIST', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> createCartInvoice(@Valid @RequestBody CartInvoiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pharmacyWebService.createCartInvoice(request));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> cancelInvoice(
            @PathVariable String id,
            @RequestParam(name = "reason", required = false) String reason) {
        return ResponseEntity.ok(pharmacyWebService.cancelOrRefundInvoice(id, "CANCELLED", reason));
    }

    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> refundInvoice(
            @PathVariable String id,
            @RequestParam(name = "reason", required = false) String reason) {
        return ResponseEntity.ok(pharmacyWebService.cancelOrRefundInvoice(id, "REFUNDED", reason));
    }

    @PostMapping("/{id}/partial-refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> partialRefundInvoice(
            @PathVariable String id,
            @Valid @RequestBody PartialRefundRequest request) {
        return ResponseEntity.ok(pharmacyWebService.partialRefundInvoice(id, request));
    }
}
