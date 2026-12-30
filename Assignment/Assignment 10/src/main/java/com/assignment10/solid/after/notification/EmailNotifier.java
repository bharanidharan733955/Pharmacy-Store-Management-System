package com.assignment10.solid.after.notification;

/**
 * Notification abstraction so OrderService does not depend on a concrete email client.
 */
public interface EmailNotifier {
    void sendOrderConfirmation(String toEmail, String orderId, double finalAmount);
}
