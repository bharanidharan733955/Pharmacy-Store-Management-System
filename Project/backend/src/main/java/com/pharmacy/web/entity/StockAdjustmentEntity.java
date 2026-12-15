package com.pharmacy.web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(
        name = "stock_adjustments",
        indexes = {
                @Index(name = "idx_stock_adj_batch", columnList = "batch_number"),
                @Index(name = "idx_stock_adj_status", columnList = "status"),
                @Index(name = "idx_stock_adj_created_at", columnList = "created_at")
        }
)
public class StockAdjustmentEntity {

    @Id
    @Column(length = 40)
    private String adjustmentId;

    @Column(nullable = false, length = 60)
    private String batchNumber;

    @Column(nullable = false, length = 40)
    private String medicineId;

    @Column(nullable = false, length = 30)
    private String adjustmentType;

    @Column(nullable = false)
    private int quantityDelta;

    @Column(nullable = false, length = 300)
    private String reason;

    @Column(nullable = false, length = 50)
    private String requestedBy;

    @Column(nullable = false, length = 25)
    private String status;

    @Column(length = 50)
    private String approvedBy;

    @Column(nullable = false, length = 30)
    private String createdAt;

    @Column(length = 30)
    private String reviewedAt;

    protected StockAdjustmentEntity() {
    }

    public StockAdjustmentEntity(String adjustmentId, String batchNumber, String medicineId, String adjustmentType,
                                 int quantityDelta, String reason, String requestedBy, String status, String createdAt) {
        this.adjustmentId = adjustmentId;
        this.batchNumber = batchNumber;
        this.medicineId = medicineId;
        this.adjustmentType = adjustmentType;
        this.quantityDelta = quantityDelta;
        this.reason = reason;
        this.requestedBy = requestedBy;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getAdjustmentId() {
        return adjustmentId;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public String getAdjustmentType() {
        return adjustmentType;
    }

    public int getQuantityDelta() {
        return quantityDelta;
    }

    public String getReason() {
        return reason;
    }

    public String getRequestedBy() {
        return requestedBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(String reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}
