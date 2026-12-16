package com.pharmacy.web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Line-item persistence for each dispensed batch in an invoice.
 * Preserves historical selling price, net revenue (excluding GST), and batch acquisition cost at sale time
 * so future price or purchase cost updates never alter historical gross profit.
 */
@Entity
@Table(
        name = "invoice_items",
        indexes = {
                @Index(name = "idx_invoice_items_invoice_id", columnList = "invoice_id"),
                @Index(name = "idx_invoice_items_medicine_id", columnList = "medicine_id"),
                @Index(name = "idx_invoice_items_batch_number", columnList = "batch_number"),
                @Index(name = "idx_invoice_items_category", columnList = "category")
        }
)
public class InvoiceItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoice_id", nullable = false)
    private InvoiceEntity invoice;

    @Column(name = "medicine_id", nullable = false, length = 40)
    private String medicineId;

    @Column(name = "medicine_name", nullable = false, length = 150)
    private String medicineName;

    @Column(name = "category", nullable = false, length = 80)
    private String category;

    @Column(name = "batch_number", nullable = false, length = 60)
    private String batchNumber;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private int returnedQuantity = 0;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitSellingPrice;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal gstPercent;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal netSubtotal;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal gstAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal refundedSubtotal = BigDecimal.ZERO;

    @Column(precision = 12, scale = 4)
    private BigDecimal unitCostAtSale;

    @Column(nullable = false)
    private boolean costMissing = false;

    protected InvoiceItemEntity() {
    }

    public InvoiceItemEntity(
            String medicineId,
            String medicineName,
            String category,
            String batchNumber,
            int quantity,
            BigDecimal unitSellingPrice,
            BigDecimal gstPercent,
            BigDecimal discountAmount,
            BigDecimal netSubtotal,
            BigDecimal gstAmount,
            BigDecimal unitCostAtSale,
            boolean costMissing
    ) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.category = category;
        this.batchNumber = batchNumber;
        this.quantity = quantity;
        this.returnedQuantity = 0;
        this.unitSellingPrice = unitSellingPrice;
        this.gstPercent = gstPercent;
        this.discountAmount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        this.netSubtotal = netSubtotal;
        this.gstAmount = gstAmount;
        this.refundedSubtotal = BigDecimal.ZERO;
        this.unitCostAtSale = unitCostAtSale;
        this.costMissing = costMissing;
    }

    public Long getId() {
        return id;
    }

    public InvoiceEntity getInvoice() {
        return invoice;
    }

    public void setInvoice(InvoiceEntity invoice) {
        this.invoice = invoice;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getCategory() {
        return category;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getReturnedQuantity() {
        return returnedQuantity;
    }

    public void setReturnedQuantity(int returnedQuantity) {
        this.returnedQuantity = returnedQuantity;
    }

    public int getNetSoldQuantity() {
        return Math.max(0, quantity - returnedQuantity);
    }

    public BigDecimal getUnitSellingPrice() {
        return unitSellingPrice;
    }

    public BigDecimal getGstPercent() {
        return gstPercent;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount != null ? discountAmount : BigDecimal.ZERO;
    }

    public BigDecimal getNetSubtotal() {
        return netSubtotal;
    }

    public BigDecimal getGstAmount() {
        return gstAmount;
    }

    public BigDecimal getRefundedSubtotal() {
        return refundedSubtotal != null ? refundedSubtotal : BigDecimal.ZERO;
    }

    public void setRefundedSubtotal(BigDecimal refundedSubtotal) {
        this.refundedSubtotal = refundedSubtotal != null ? refundedSubtotal : BigDecimal.ZERO;
    }

    public BigDecimal getUnitCostAtSale() {
        return unitCostAtSale;
    }

    public boolean isCostMissing() {
        return costMissing || unitCostAtSale == null;
    }
}
