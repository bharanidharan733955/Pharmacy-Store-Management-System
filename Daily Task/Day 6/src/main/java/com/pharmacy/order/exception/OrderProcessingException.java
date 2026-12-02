package com.pharmacy.order.exception;

public class OrderProcessingException extends Exception {
    private final String orderId;

    public OrderProcessingException(String orderId, String message) {
        super(String.format("Order [%s] processing failed: %s", orderId, message));
        this.orderId = orderId;
    }

    public OrderProcessingException(String orderId, String message, Throwable cause) {
        super(String.format("Order [%s] processing failed: %s", orderId, message), cause);
        this.orderId = orderId;
    }

    public String getOrderId() {
        return orderId;
    }
}
