package com.day41.order;

import java.math.BigDecimal;
import java.util.UUID;

public class OrderService {

    private final OrderRepository orderRepository;
    private final NotificationSender notificationSender;

    public OrderService(OrderRepository orderRepository, NotificationSender notificationSender) {
        this.orderRepository = orderRepository;
        this.notificationSender = notificationSender;
    }

    public Order placeOrder(String customerEmail, String sku, int quantity, BigDecimal unitPrice) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Unit price must be positive");
        }

        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(quantity));
        Order order = new Order(orderId, customerEmail, sku, quantity, total, "PLACED");

        Order saved = orderRepository.save(order);
        notificationSender.sendConfirmation(saved.getCustomerEmail(), saved.getId());
        return saved;
    }

    public Order cancelOrder(String orderId) {
        Order existing = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("Order not found: " + orderId));
        existing.setStatus("CANCELLED");
        return orderRepository.save(existing);
    }
}
