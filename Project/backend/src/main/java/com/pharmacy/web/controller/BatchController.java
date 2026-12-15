package com.pharmacy.web.controller;

import com.pharmacy.core.model.Batch;
import com.pharmacy.web.dto.CreatePurchaseOrderRequest;
import com.pharmacy.web.dto.CreatePurchaseRequestDTO;
import com.pharmacy.web.dto.PurchaseEntryRequest;
import com.pharmacy.web.dto.ReceiveOrderItemRequest;
import com.pharmacy.web.dto.StockAdjustmentRequest;
import com.pharmacy.web.service.PharmacyWebService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/batches")
public class BatchController {

    private final PharmacyWebService pharmacyWebService;

    public BatchController(PharmacyWebService pharmacyWebService) {
        this.pharmacyWebService = pharmacyWebService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PHARMACIST', 'ADMIN')")
    public ResponseEntity<List<Batch>> getAllBatches() {
        return ResponseEntity.ok(pharmacyWebService.getAllBatches());
    }

    @GetMapping("/detailed")
    @PreAuthorize("hasAnyRole('PHARMACIST', 'ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAllBatchesDetailed() {
        return ResponseEntity.ok(pharmacyWebService.getAllBatchesDetailed());
    }

    @GetMapping("/medicine/{medicineId}")
    @PreAuthorize("hasAnyRole('PHARMACIST', 'ADMIN')")
    public ResponseEntity<List<Batch>> getBatchesForMedicine(@PathVariable String medicineId) {
        return ResponseEntity.ok(pharmacyWebService.getBatchesForMedicine(medicineId));
    }

    @GetMapping("/purchases")
    @PreAuthorize("hasAnyRole('PHARMACIST', 'ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAllPurchases() {
        return ResponseEntity.ok(pharmacyWebService.getAllPurchases());
    }

    @PostMapping("/purchase")
    @PreAuthorize("hasAnyRole('PHARMACIST', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> recordPurchase(@Valid @RequestBody PurchaseEntryRequest request) {
        Map<String, Object> log = pharmacyWebService.recordPurchase(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(log);
    }

    @PostMapping("/purchases/{purchaseId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> approvePurchase(
            @PathVariable String purchaseId,
            @RequestParam(name = "approved", defaultValue = "true") boolean approved) {
        return ResponseEntity.ok(pharmacyWebService.approvePurchase(purchaseId, approved));
    }

    @GetMapping("/purchase-requests")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<Map<String, Object>>> getAllPurchaseRequests() {
        return ResponseEntity.ok(pharmacyWebService.getAllPurchaseRequests());
    }

    @PostMapping("/purchase-requests")
    @PreAuthorize("hasRole('PHARMACIST')")
    public ResponseEntity<Map<String, Object>> createPurchaseRequest(@Valid @RequestBody CreatePurchaseRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pharmacyWebService.createPurchaseRequest(request));
    }

    @PostMapping("/purchase-requests/{requestId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> rejectPurchaseRequest(
            @PathVariable String requestId,
            @RequestParam(name = "reason", defaultValue = "") String reason) {
        return ResponseEntity.ok(pharmacyWebService.rejectPurchaseRequest(requestId, reason));
    }

    @GetMapping("/purchase-orders")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<Map<String, Object>>> getAllPurchaseOrders() {
        return ResponseEntity.ok(pharmacyWebService.getAllPurchaseOrders());
    }

    @PostMapping("/purchase-orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createPurchaseOrder(@Valid @RequestBody CreatePurchaseOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pharmacyWebService.createPurchaseOrder(request));
    }

    @PatchMapping("/purchase-orders/{orderId}/items/{itemId}/receive")
    @PreAuthorize("hasRole('PHARMACIST')")
    public ResponseEntity<Map<String, Object>> togglePurchaseOrderItemReceipt(
            @PathVariable String orderId,
            @PathVariable Long itemId,
            @RequestBody ReceiveOrderItemRequest request) {
        return ResponseEntity.ok(pharmacyWebService.togglePurchaseOrderItemReceipt(orderId, itemId, request));
    }

    @PostMapping("/purchase-orders/{orderId}/confirm-received")
    @PreAuthorize("hasRole('PHARMACIST')")
    public ResponseEntity<Map<String, Object>> confirmPurchaseOrderReceived(@PathVariable String orderId) {
        return ResponseEntity.ok(pharmacyWebService.confirmPurchaseOrderReceived(orderId));
    }

    @GetMapping("/expired")
    @PreAuthorize("hasAnyRole('PHARMACIST', 'ADMIN')")
    public ResponseEntity<List<Batch>> getExpiredBatches() {
        return ResponseEntity.ok(pharmacyWebService.getExpiredBatches());
    }

    @GetMapping("/quarantined")
    @PreAuthorize("hasAnyRole('PHARMACIST', 'ADMIN')")
    public ResponseEntity<List<Batch>> getQuarantinedBatches() {
        return ResponseEntity.ok(pharmacyWebService.getQuarantinedBatches());
    }

    @PostMapping("/quarantine")
    @PreAuthorize("hasRole('PHARMACIST')")
    public ResponseEntity<Map<String, Object>> quarantineExpiredBatches() {
        return ResponseEntity.ok(pharmacyWebService.quarantineExpiredBatches());
    }

    @PostMapping("/{batchNumber}/declare-expired")
    @PreAuthorize("hasRole('PHARMACIST')")
    public ResponseEntity<Map<String, Object>> declareBatchExpired(@PathVariable String batchNumber) {
        return ResponseEntity.ok(pharmacyWebService.declareBatchExpired(batchNumber));
    }

    @PostMapping("/{batchNumber}/move-to-return")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> moveBatchToReturn(@PathVariable String batchNumber) {
        return ResponseEntity.ok(pharmacyWebService.moveBatchToReturn(batchNumber));
    }

    @GetMapping("/adjustments")
    @PreAuthorize("hasAnyRole('PHARMACIST', 'ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAllAdjustments() {
        return ResponseEntity.ok(pharmacyWebService.getAllStockAdjustments());
    }

    @PostMapping("/adjustments")
    @PreAuthorize("hasAnyRole('PHARMACIST', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> recordStockAdjustment(@Valid @RequestBody StockAdjustmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pharmacyWebService.recordStockAdjustment(request));
    }

    @PostMapping("/adjustments/{adjustmentId}/authorize")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> authorizeAdjustment(
            @PathVariable String adjustmentId,
            @RequestParam(name = "approved", defaultValue = "true") boolean approved) {
        return ResponseEntity.ok(pharmacyWebService.authorizeStockAdjustment(adjustmentId, approved));
    }
}
