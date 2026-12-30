package com.day40.fee;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Tiered FeeCalculator using BigDecimal with HALF_UP rounding:
 *   - null, < 0, or > 100,000 -> IllegalArgumentException
 *   - amount == 0             -> 0.00
 *   - 0 < amount <= 100       -> 5.00 flat fee
 *   - 100 < amount <= 1,000   -> 2% of amount
 *   - 1,000 < amount <= 100,000 -> 1% of amount (capped at 500.00)
 */
public class FeeCalculator {

    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal TIER1_MAX = new BigDecimal("100.00");
    private static final BigDecimal TIER2_MAX = new BigDecimal("1000.00");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("100000.00");
    private static final BigDecimal FLAT_FEE = new BigDecimal("5.00");
    private static final BigDecimal TIER2_RATE = new BigDecimal("0.02");
    private static final BigDecimal TIER3_RATE = new BigDecimal("0.01");
    private static final BigDecimal FEE_CAP = new BigDecimal("500.00");

    public BigDecimal calculateFee(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount must not be null");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount must not be negative");
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("Amount exceeds maximum limit of 100000.00");
        }

        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            return ZERO;
        }
        if (amount.compareTo(TIER1_MAX) <= 0) {
            return FLAT_FEE;
        }
        if (amount.compareTo(TIER2_MAX) <= 0) {
            return amount.multiply(TIER2_RATE).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal fee = amount.multiply(TIER3_RATE).setScale(2, RoundingMode.HALF_UP);
        return fee.compareTo(FEE_CAP) > 0 ? FEE_CAP : fee;
    }
}
