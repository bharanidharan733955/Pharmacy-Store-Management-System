package com.subscription.model;

import java.time.LocalDateTime;

public record Subscription(
        String subscriptionId,
        String subscriberName,
        String email,
        SubscriptionPlan plan,
        LocalDateTime startedAtIst
) {

    public Subscription {
        if (subscriptionId == null || subscriptionId.isBlank()) {
            throw new IllegalArgumentException("Subscription ID must not be blank.");
        }
        if (subscriberName == null || subscriberName.isBlank()) {
            throw new IllegalArgumentException("Subscriber name must not be blank.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Subscriber email must not be blank.");
        }
        if (plan == null) {
            throw new IllegalArgumentException("Subscription plan must not be null.");
        }
        if (startedAtIst == null) {
            throw new IllegalArgumentException("Start timestamp must not be null.");
        }
        subscriptionId = subscriptionId.trim().toUpperCase();
        subscriberName = subscriberName.trim();
        email = email.trim().toLowerCase();
    }
}
