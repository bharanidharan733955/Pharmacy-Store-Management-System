package com.pharmacy.web.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "invoices",
        indexes = {
                @Index(name = "idx_invoices_status", columnList = "status"),
                @Index(name = "idx_invoices_timestamp", columnList = "timestamp"),
                @Index(name = "idx_invoices_medicine_id", columnList = "medicine_id")
        }
)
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

    @Column(length = 40)
    private String medicineId;

    @Column(length = 60)
    private String batchNumber;

    private Double subtotalAmount;

    private Double gstAmount;

    @Column(length = 30)
    private String paymentMethod;

    @Column(length = 25)
    private String status;

    @Column(length = 100)
    private String prescriptionReference;

    @Column(length = 50)
    private String billedBy;

    @Column(length = 2000)
    private String itemsSummary;

    private Double refundedAmount = 0.0;

    private Integer returnedQuantity = 0;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceItemEntity> items = new ArrayList<>();

    protected InvoiceEntity() {
    }

    public InvoiceEntity(String invoiceId, String medicineName, int quantity, double totalAmount, String timestamp) {
        this.invoiceId = invoiceId;
        this.medicineName = medicineName;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.timestamp = timestamp;
        this.status = "PAID";
        this.paymentMethod = "CASH";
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

    public String getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(String medicineId) {
        this.medicineId = medicineId;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public double getSubtotalAmount() {
        return subtotalAmount == null ? totalAmount : subtotalAmount;
    }

    public void setSubtotalAmount(double subtotalAmount) {
        this.subtotalAmount = subtotalAmount;
    }

    public double getGstAmount() {
        return gstAmount == null ? 0.0 : gstAmount;
    }

    public void setGstAmount(double gstAmount) {
        this.gstAmount = gstAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod == null ? "CASH" : paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() {
        return status == null ? "PAID" : status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPrescriptionReference() {
        return prescriptionReference;
    }

    public void setPrescriptionReference(String prescriptionReference) {
        this.prescriptionReference = prescriptionReference;
    }

    public String getBilledBy() {
        return billedBy;
    }

    public void setBilledBy(String billedBy) {
        this.billedBy = billedBy;
    }

    public String getItemsSummary() {
        return itemsSummary;
    }

    public void setItemsSummary(String itemsSummary) {
        this.itemsSummary = itemsSummary;
    }

    public double getRefundedAmount() {
        return refundedAmount == null ? 0.0 : refundedAmount;
    }

    public void setRefundedAmount(double refundedAmount) {
        this.refundedAmount = refundedAmount;
    }

    public int getReturnedQuantity() {
        return returnedQuantity == null ? 0 : returnedQuantity;
    }

    public void setReturnedQuantity(int returnedQuantity) {
        this.returnedQuantity = returnedQuantity;
    }

    public List<InvoiceItemEntity> getItems() {
        return items;
    }

    public void addItem(InvoiceItemEntity item) {
        items.add(item);
        item.setInvoice(this);
    }
}
