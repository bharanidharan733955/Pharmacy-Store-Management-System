package com.pharmacy.practical.exception;

/**
 * Base checked exception for recoverable pharmacy business-rule violations.
 */
public class PharmacyBusinessException extends Exception {

    private final String errorCode;

    public PharmacyBusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}

