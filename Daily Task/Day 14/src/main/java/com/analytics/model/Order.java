package com.analytics.model;

import java.util.List;

public record Order(String orderId, String customerName, OrderStatus status, List<OrderLine> items) {

    public Order {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID must not be blank.");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name must not be blank.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Order status must not be null.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one line item.");
        }
        orderId = orderId.trim();
        customerName = customerName.trim();
        items = List.copyOf(items);
    }

    public boolean isCompleted() {
        return status == OrderStatus.COMPLETED;
    }

    public double totalRevenue() {
        return items.stream()
                .mapToDouble(OrderLine::lineRevenue)
                .sum();
    }

    public int totalUnits() {
        return items.stream()
                .mapToInt(OrderLine::quantity)
                .sum();
    }
}
