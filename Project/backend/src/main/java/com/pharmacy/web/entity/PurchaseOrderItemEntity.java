package com.pharmacy.web.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "purchase_order_items")
public class PurchaseOrderItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private PurchaseOrderEntity order;

    @Column(nullable = false, length = 40)
    private String medicineId;

    @Column(nullable = false, length = 150)
    private String medicineName;

    @Column(nullable = false)
    private int orderedQuantity;

    private Double expectedUnitCost;

    private Double profitPercentage;

    @Column(nullable = false)
    private boolean received;

    @Column(length = 60)
    private String batchNumber;

    @Column(length = 30)
    private String expiryDate;

    @Column(length = 60)
    private String receivedBy;

    @Column(length = 30)
    private String receivedAt;

    protected PurchaseOrderItemEntity() {
    }

    public PurchaseOrderItemEntity(String medicineId, String medicineName, int orderedQuantity, Double expectedUnitCost) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.orderedQuantity = orderedQuantity;
        this.expectedUnitCost = expectedUnitCost;
        this.received = false;
    }

    public Long getId() {
        return id;
    }

    public PurchaseOrderEntity getOrder() {
        return order;
    }

    public void setOrder(PurchaseOrderEntity order) {
        this.order = order;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public int getOrderedQuantity() {
        return orderedQuantity;
    }

    public Double getExpectedUnitCost() {
        return expectedUnitCost;
    }

    public Double getProfitPercentage() {
        return profitPercentage;
    }

    public void setProfitPercentage(Double profitPercentage) {
        this.profitPercentage = profitPercentage;
    }

    public boolean isReceived() {
        return received;
    }

    public void setReceived(boolean received) {
        this.received = received;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getReceivedBy() {
        return receivedBy;
    }

    public void setReceivedBy(String receivedBy) {
        this.receivedBy = receivedBy;
    }

    public String getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(String receivedAt) {
        this.receivedAt = receivedAt;
    }
}
