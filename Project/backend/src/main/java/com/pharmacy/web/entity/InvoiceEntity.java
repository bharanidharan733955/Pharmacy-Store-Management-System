package com.pharmacy.web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "invoices")
public class InvoiceEntity {

    @Id
    @Column(length = 40)
    private String invoiceId;

    @Column(nullable = false, length = 150)
    private String medicineName;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private double totalAmount;

    @Column(nullable = false, length = 30)
    private String timestamp;

    protected InvoiceEntity() {
    }

    public InvoiceEntity(String invoiceId, String medicineName, int quantity, double totalAmount, String timestamp) {
        this.invoiceId = invoiceId;
        this.medicineName = medicineName;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.timestamp = timestamp;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getTimestamp() {
        return timestamp;
    }
}
