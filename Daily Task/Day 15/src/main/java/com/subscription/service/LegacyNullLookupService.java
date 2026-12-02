package com.subscription.service;

import com.subscription.model.Subscription;

import java.util.HashMap;
import java.util.Map;

public class LegacyNullLookupService {

    private final Map<String, Subscription> store = new HashMap<>();

    public void register(Subscription subscription) {
        if (subscription != null) {
            store.put(subscription.subscriptionId(), subscription);
        }
    }

    public Subscription findById(String subscriptionId) {
        if (subscriptionId == null) {
            return null;
        }
        String key = subscriptionId.trim().toUpperCase();
        if (key.isEmpty()) {
            return null;
        }
        return store.get(key);
    }

    public String findEmailById(String subscriptionId) {
        Subscription sub = findById(subscriptionId);
        if (sub == null) {
            return null;
        }
        return sub.email();
    }
}
