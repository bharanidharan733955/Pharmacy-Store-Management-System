package com.payment.service;

public interface Refundable {

    boolean processRefund(double refundAmount);

    double getMaxRefundableAmount();

    boolean isEligibleForRefund();

    default double calculateRefundFee(double amount, double feePercentage) {
        if (amount <= 0 || feePercentage < 0) {
            return 0.0;
        }
        return amount * (feePercentage / 100.0);
    }
}
