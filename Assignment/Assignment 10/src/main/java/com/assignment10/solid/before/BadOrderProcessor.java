package com.assignment10.solid.before;

import java.util.HashMap;
import java.util.Map;

/**
 * ANTI-PATTERN (Before Refactoring):
 * Violates the Single Responsibility Principle (SRP) because one class has
 * THREE separate reasons to change:
 *   1. Validation rules
 *   2. Database persistence logic
 *   3. Email notification formatting/sending
 */
public class BadOrderProcessor {

    private final Map<String, Double> fakeDatabase = new HashMap<>();

    public void processOrder(String orderId, String customerEmail, double amount) {
        // Responsibility 1: Validation
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID is required");
        }
        if (customerEmail == null || !customerEmail.contains("@")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        // Responsibility 2: Database Access
        fakeDatabase.put(orderId, amount);
        System.out.println("[DB] Saved order " + orderId + " = " + amount);

        // Responsibility 3: Email Sending
        System.out.println("[EMAIL] To: " + customerEmail + " | Subject: Order Confirmed | Body: " + orderId);
    }
}
