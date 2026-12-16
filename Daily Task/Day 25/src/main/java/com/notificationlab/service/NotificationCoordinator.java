package com.notificationlab.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Demonstrates constructor injection using both @Primary (defaultSender -> Email)
 * and @Qualifier("smsNotificationSender") (smsSender -> SMS).
 */
@Service
public class NotificationCoordinator {

    private final NotificationSender primarySender;
    private final NotificationSender smsSender;

    public NotificationCoordinator(
            NotificationSender primarySender,
            @Qualifier("smsNotificationSender") NotificationSender smsSender
    ) {
        this.primarySender = primarySender;
        this.smsSender = smsSender;
        System.out.println("[DI] Constructor injected primarySender=" + primarySender.channel()
                + " (hash=" + System.identityHashCode(primarySender) + "), smsSender=" + smsSender.channel()
                + " (hash=" + System.identityHashCode(smsSender) + ")");
    }

    public void notifyOrderConfirmation(String email, String phone, String orderId) {
        primarySender.send(email, "Order " + orderId + " confirmed via @Primary bean.");
        smsSender.send(phone, "Order " + orderId + " confirmed via @Qualifier(\"smsNotificationSender\").");
    }
}
