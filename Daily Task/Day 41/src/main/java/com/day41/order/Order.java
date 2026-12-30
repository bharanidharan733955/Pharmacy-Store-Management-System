package com.day41.order;

import java.math.BigDecimal;

public class Order {
    private final String id;
    private final String customerEmail;
    private final String sku;
    private final int quantity;
    private final BigDecimal totalAmount;
    private String status;

    public Order(String id, String customerEmail, String sku, int quantity, BigDecimal totalAmount, String status) {
        this.id = id;
        this.customerEmail = customerEmail;
        this.sku = sku;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public String getId() { return id; }
    public String getCustomerEmail() { return customerEmail; }
    public String getSku() { return sku; }
    public int getQuantity() { return quantity; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
