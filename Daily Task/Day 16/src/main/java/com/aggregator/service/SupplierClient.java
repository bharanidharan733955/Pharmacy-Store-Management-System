package com.aggregator.service;

import com.aggregator.exception.SupplierUnavailableException;
import com.aggregator.model.SupplierQuote;

public class SupplierClient {

    private final String supplierName;
    private final long delayMs;
    private final double quotedPrice;
    private final boolean simulateFailure;

    public SupplierClient(String supplierName, long delayMs, double quotedPrice) {
        this(supplierName, delayMs, quotedPrice, false);
    }

    public SupplierClient(String supplierName, long delayMs, double quotedPrice, boolean simulateFailure) {
        if (supplierName == null || supplierName.isBlank()) {
            throw new IllegalArgumentException("Supplier name must not be blank.");
        }
        if (delayMs < 0) {
            throw new IllegalArgumentException("Delay cannot be negative.");
        }
        if (quotedPrice < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        this.supplierName = supplierName.trim();
        this.delayMs = delayMs;
        this.quotedPrice = quotedPrice;
        this.simulateFailure = simulateFailure;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public SupplierQuote fetchQuote(String productName) {
        long startNs = System.nanoTime();
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new SupplierUnavailableException(supplierName, "Interrupted during fetch");
        }
        if (simulateFailure) {
            throw new SupplierUnavailableException(supplierName, "HTTP 503 Service Unavailable");
        }
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
        return SupplierQuote.availableQuote(supplierName, productName, quotedPrice, elapsedMs);
    }
}
