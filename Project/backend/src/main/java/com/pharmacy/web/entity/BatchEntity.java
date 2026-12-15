package com.pharmacy.web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(
        name = "batches",
        indexes = {
                @Index(name = "idx_batches_medicine_id", columnList = "medicine_id"),
                @Index(name = "idx_batches_expiry_date", columnList = "expiry_date"),
                @Index(name = "idx_batches_quarantine_disp", columnList = "quarantined, expiry_disposition")
        }
)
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

    @Column(length = 30)
    private String expiryDisposition;

    @Column(length = 60)
    private String declaredExpiredBy;

    @Column(length = 30)
    private String declaredExpiredAt;

    @Column(length = 60)
    private String returnedBy;

    @Column(length = 30)
    private String returnedAt;

    private Integer returnedQuantity;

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

    public String getExpiryDisposition() {
        if (expiryDisposition != null) {
            return expiryDisposition;
        }
        return quarantined ? "DECLARED_EXPIRED" : "ACTIVE";
    }

    public void setExpiryDisposition(String expiryDisposition) {
        this.expiryDisposition = expiryDisposition;
    }

    public String getDeclaredExpiredBy() {
        return declaredExpiredBy;
    }

    public void setDeclaredExpiredBy(String declaredExpiredBy) {
        this.declaredExpiredBy = declaredExpiredBy;
    }

    public String getDeclaredExpiredAt() {
        return declaredExpiredAt;
    }

    public void setDeclaredExpiredAt(String declaredExpiredAt) {
        this.declaredExpiredAt = declaredExpiredAt;
    }

    public String getReturnedBy() {
        return returnedBy;
    }

    public void setReturnedBy(String returnedBy) {
        this.returnedBy = returnedBy;
    }

    public String getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(String returnedAt) {
        this.returnedAt = returnedAt;
    }

    public Integer getReturnedQuantity() {
        return returnedQuantity;
    }

    public void setReturnedQuantity(Integer returnedQuantity) {
        this.returnedQuantity = returnedQuantity;
    }
}
