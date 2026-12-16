package com.pharmacy.web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(
        name = "purchase_logs",
        indexes = {
                @Index(name = "idx_purchase_logs_supplier_id", columnList = "supplier_id"),
                @Index(name = "idx_purchase_logs_medicine_id", columnList = "medicine_id"),
                @Index(name = "idx_purchase_logs_approval_status", columnList = "approval_status")
        }
)
public class PurchaseLogEntity {

    @Id
    @Column(length = 40)
    private String purchaseId;

    @Column(nullable = false, length = 40)
    private String supplierId;

    @Column(nullable = false, length = 150)
    private String supplierName;

    @Column(nullable = false, length = 40)
    private String medicineId;

    @Column(nullable = false, length = 150)
    private String medicineName;

    @Column(nullable = false, length = 60)
    private String batchNumber;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, length = 30)
    private String expiryDate;

    @Column(nullable = false, length = 30)
    private String timestamp;

    private Double unitCost;

    private Double profitPercentage;

    @Column(length = 30)
    private String approvalStatus;

    @Column(length = 50)
    private String recordedBy;

    @Column(length = 50)
    private String approvedBy;

    @Column(length = 30)
    private String approvedAt;

    protected PurchaseLogEntity() {
    }

    public PurchaseLogEntity(String purchaseId, String supplierId, String supplierName, String medicineId,
                             String medicineName, String batchNumber, int quantity, String expiryDate, String timestamp) {
        this.purchaseId = purchaseId;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.batchNumber = batchNumber;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.timestamp = timestamp;
        this.approvalStatus = "APPROVED";
    }

    public String getPurchaseId() {
        return purchaseId;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public double getUnitCost() {
        return unitCost == null ? 0.0 : unitCost;
    }

    public void setUnitCost(double unitCost) {
        this.unitCost = unitCost;
    }

    public Double getProfitPercentage() {
        return profitPercentage;
    }

    public void setProfitPercentage(Double profitPercentage) {
        this.profitPercentage = profitPercentage;
    }

    public String getApprovalStatus() {
        return approvalStatus == null ? "APPROVED" : approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public String getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(String approvedAt) {
        this.approvedAt = approvedAt;
    }
}
