package com.day41.order;

public interface NotificationSender {
    void sendConfirmation(String customerEmail, String orderId);
}
