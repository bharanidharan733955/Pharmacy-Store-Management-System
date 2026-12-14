package com.pharmacy.web.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_orders")
public class PurchaseOrderEntity {

    @Id
    @Column(length = 40)
    private String orderId;

    @Column(nullable = false, length = 40)
    private String supplierId;

    @Column(nullable = false, length = 150)
    private String supplierName;

    @Column(nullable = false, length = 60)
    private String orderedBy;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(nullable = false, length = 30)
    private String createdAt;

    @Column(length = 30)
    private String completedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<PurchaseOrderItemEntity> items = new ArrayList<>();

    protected PurchaseOrderEntity() {
    }

    public PurchaseOrderEntity(String orderId, String supplierId, String supplierName,
                               String orderedBy, String status, String createdAt) {
        this.orderId = orderId;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.orderedBy = orderedBy;
        this.status = status;
        this.createdAt = createdAt;
    }

    public void addItem(PurchaseOrderItemEntity item) {
        item.setOrder(this);
        this.items.add(item);
    }

    public String getOrderId() {
        return orderId;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public String getOrderedBy() {
        return orderedBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(String completedAt) {
        this.completedAt = completedAt;
    }

    public List<PurchaseOrderItemEntity> getItems() {
        return items;
    }
}
