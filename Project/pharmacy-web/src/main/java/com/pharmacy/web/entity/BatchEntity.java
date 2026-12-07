package com.pharmacy.web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "batches")
public class BatchEntity {

    @Id
    @Column(length = 60)
    private String batchNumber;

    @Column(nullable = false, length = 40)
    private String medicineId;

    @Column(nullable = false)
    private LocalDate expiryDate;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private boolean quarantined;

    protected BatchEntity() {
    }

    public BatchEntity(String batchNumber, String medicineId, LocalDate expiryDate, int quantity, boolean quarantined) {
        this.batchNumber = batchNumber;
        this.medicineId = medicineId;
        this.expiryDate = expiryDate;
        this.quantity = quantity;
        this.quarantined = quarantined;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public boolean isQuarantined() {
        return quarantined;
    }

    public void setQuarantined(boolean quarantined) {
        this.quarantined = quarantined;
    }

    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }
}
