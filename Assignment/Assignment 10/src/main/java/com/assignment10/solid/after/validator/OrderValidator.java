package com.assignment10.solid.after.validator;

import com.assignment10.solid.after.model.Order;

/**
 * Single Responsibility: validate Order input only.
 */
public class OrderValidator {
    public void validate(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (order.getId() == null || order.getId().isBlank()) {
            throw new IllegalArgumentException("Order ID is required");
        }
        if (order.getCustomerEmail() == null || !order.getCustomerEmail().contains("@")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        if (order.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}
