package com.subscription.exception;

public class SubscriptionNotFoundException extends RuntimeException {

    private final String subscriptionId;

    public SubscriptionNotFoundException(String subscriptionId) {
        super("Subscription not found for ID: " + subscriptionId);
        this.subscriptionId = subscriptionId;
    }

    public String getSubscriptionId() {
        return subscriptionId;
    }
}
