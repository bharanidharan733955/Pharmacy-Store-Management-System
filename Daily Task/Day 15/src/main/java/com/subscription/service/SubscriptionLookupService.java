package com.subscription.service;

import com.subscription.exception.SubscriptionNotFoundException;
import com.subscription.model.Subscription;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class SubscriptionLookupService {

    private final Map<String, Subscription> store = new LinkedHashMap<>();
    private final SubscriptionCalculator calculator;

    public SubscriptionLookupService(SubscriptionCalculator calculator) {
        this.calculator = calculator;
    }

    public void register(Subscription subscription) {
        if (subscription == null) {
            throw new IllegalArgumentException("Subscription must not be null.");
        }
        store.put(subscription.subscriptionId(), subscription);
    }

    public Optional<Subscription> findById(String subscriptionId) {
        return Optional.ofNullable(subscriptionId)
                .map(String::trim)
                .filter(Predicate.not(String::isEmpty))
                .map(String::toUpperCase)
                .map(store::get);
    }

    public Optional<String> findEmailById(String subscriptionId) {
        return findById(subscriptionId)
                .map(Subscription::email);
    }

    public Subscription getByIdOrThrow(String subscriptionId) {
        return findById(subscriptionId)
                .orElseThrow(() -> new SubscriptionNotFoundException(subscriptionId));
    }

    public String getExpirySummaryOrThrow(String subscriptionId) {
        Subscription sub = getByIdOrThrow(subscriptionId);
        SubscriptionCalculator.TimelineReport report = calculator.evaluate(sub);
        return String.format("%s (%s) | Status: %s | IST Expiry: %s | UTC Expiry: %s",
                sub.subscriptionId(),
                sub.subscriberName(),
                report.status(),
                report.expiryAtIst(),
                report.expiryAtUtc());
    }

    public List<Subscription> findAll() {
        return List.copyOf(store.values());
    }
}
