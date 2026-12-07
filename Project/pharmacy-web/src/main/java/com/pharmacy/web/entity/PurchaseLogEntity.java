package com.pharmacy.web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "purchase_logs")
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
}
