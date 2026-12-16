package com.notificationlab.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Prototype-scoped NotificationSender implementation for SMS.
 * Selected explicitly via @Qualifier("smsNotificationSender").
 */
@Component("smsNotificationSender")
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class SmsNotificationSender implements NotificationSender {

    public SmsNotificationSender() {
        System.out.println("[LIFECYCLE][SMS][PROTOTYPE] 1. Constructor called (identityHashCode="
                + System.identityHashCode(this) + ")");
    }

    @PostConstruct
    public void onPostConstruct() {
        System.out.println("[LIFECYCLE][SMS][PROTOTYPE] 2. @PostConstruct executed (identityHashCode="
                + System.identityHashCode(this) + ")");
    }

    @Override
    public String channel() {
        return "SMS";
    }

    @Override
    public void send(String recipient, String message) {
        System.out.println("[SMS -> " + recipient + "] (instance=" + System.identityHashCode(this) + "): " + message);
    }

    @PreDestroy
    public void onPreDestroy() {
        // Note: Spring container does not invoke @PreDestroy on prototype-scoped beans automatically.
        System.out.println("[LIFECYCLE][SMS][PROTOTYPE] @PreDestroy (manual cleanup only)");
    }
}
