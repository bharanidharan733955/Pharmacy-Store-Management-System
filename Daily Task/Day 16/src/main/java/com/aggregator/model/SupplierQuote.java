package com.aggregator.model;

public record SupplierQuote(
        String supplierName,
        String productName,
        double price,
        long latencyMs,
        boolean available,
        String statusMessage
) {

    public static SupplierQuote availableQuote(String supplierName, String productName, double price, long latencyMs) {
        return new SupplierQuote(supplierName, productName, price, latencyMs, true, "OK");
    }

    public static SupplierQuote fallbackQuote(String supplierName, String productName, String errorReason) {
        return new SupplierQuote(supplierName, productName, -1.0, 0L, false, "FALLBACK (" + errorReason + ")");
    }
}
