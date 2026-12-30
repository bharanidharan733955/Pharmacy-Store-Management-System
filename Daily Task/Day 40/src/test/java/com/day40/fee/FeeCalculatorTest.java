package com.day40.fee;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("FeeCalculator Tests - Normal, Boundaries & Exceptions")
class FeeCalculatorTest {

    private final FeeCalculator calculator = new FeeCalculator();

    @ParameterizedTest(name = "amount={0} -> expectedFee={1}")
    @CsvSource({
            "0.00,      0.00",   // zero boundary
            "0.01,      5.00",   // just above zero (tier 1 lower)
            "50.00,     5.00",   // tier 1 normal
            "100.00,    5.00",   // tier 1 upper boundary
            "100.01,    2.00",   // tier 2 lower boundary (2% of 100.01 = 2.0002 -> 2.00)
            "500.00,   10.00",   // tier 2 normal (2% of 500)
            "1000.00,  20.00",   // tier 2 upper boundary
            "1000.01,  10.00",   // tier 3 lower boundary (1% of 1000.01 = 10.0001 -> 10.00)
            "25000.00, 250.00",  // tier 3 normal (1% of 25000)
            "50000.00, 500.00",  // fee cap exact boundary
            "100000.00, 500.00"  // max amount boundary (capped at 500.00)
    })
    @DisplayName("Parameterized: calculates exact fee across 11 normal and boundary cases")
    void testValidAndBoundaryAmounts(String amountStr, String expectedFeeStr) {
        BigDecimal actual = calculator.calculateFee(new BigDecimal(amountStr));
        assertEquals(new BigDecimal(expectedFeeStr), actual);
    }

    @ParameterizedTest(name = "invalid amount={0} throws IllegalArgumentException")
    @ValueSource(strings = { "-0.01", "-100.00", "100000.01", "999999.99" })
    @DisplayName("Parameterized: rejects negative and out-of-range amounts")
    void testInvalidAmountsThrow(String invalidAmount) {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateFee(new BigDecimal(invalidAmount)));
    }

    @Test
    @DisplayName("Rejects null amount with IllegalArgumentException")
    void testNullAmountThrows() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateFee(null));
    }
}
