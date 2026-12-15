package com.pharmacy.web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(
        name = "purchase_requests",
        indexes = {
                @Index(name = "idx_purchase_requests_status", columnList = "status"),
                @Index(name = "idx_purchase_requests_medicine_id", columnList = "medicine_id")
        }
)
public class PurchaseRequestEntity {

    @Id
    @Column(length = 40)
    private String requestId;

    @Column(nullable = false, length = 40)
    private String medicineId;

    @Column(nullable = false, length = 150)
    private String medicineName;

    @Column(nullable = false)
    private int requestedQuantity;

    @Column(length = 250)
    private String reason;

    @Column(nullable = false, length = 60)
    private String requestedBy;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(length = 40)
    private String orderId;

    @Column(length = 60)
    private String reviewedBy;

    @Column(nullable = false, length = 30)
    private String createdAt;

    @Column(length = 30)
    private String reviewedAt;

    protected PurchaseRequestEntity() {
    }

    public PurchaseRequestEntity(String requestId, String medicineId, String medicineName,
                                 int requestedQuantity, String reason, String requestedBy,
                                 String status, String createdAt) {
        this.requestId = requestId;
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.requestedQuantity = requestedQuantity;
        this.reason = reason;
        this.requestedBy = requestedBy;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public int getRequestedQuantity() {
        return requestedQuantity;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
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

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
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
