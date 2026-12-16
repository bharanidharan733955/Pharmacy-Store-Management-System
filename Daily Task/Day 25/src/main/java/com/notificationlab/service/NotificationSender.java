package com.notificationlab.service;

public interface NotificationSender {
    String channel();

    void send(String recipient, String message);
}
