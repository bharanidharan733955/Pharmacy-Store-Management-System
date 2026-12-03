package com.aggregator.exception;

public class SupplierUnavailableException extends RuntimeException {

    private final String supplierName;

    public SupplierUnavailableException(String supplierName, String reason) {
        super(supplierName + " failed: " + reason);
        this.supplierName = supplierName;
    }

    public String getSupplierName() {
        return supplierName;
    }
}
