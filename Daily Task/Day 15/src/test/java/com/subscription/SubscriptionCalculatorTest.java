package com.subscription;

import com.subscription.exception.SubscriptionNotFoundException;
import com.subscription.model.Subscription;
import com.subscription.model.SubscriptionPlan;
import com.subscription.model.SubscriptionStatus;
import com.subscription.service.LegacyNullLookupService;
import com.subscription.service.SubscriptionCalculator;
import com.subscription.service.SubscriptionLookupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 15 - Subscription Calculator & Optional Lookup Tests")
public class SubscriptionCalculatorTest {

    private static final Clock FIXED_IST_CLOCK = Clock.fixed(
            Instant.parse("2026-12-02T10:00:00Z"),
            SubscriptionCalculator.IST_ZONE
    );

    private SubscriptionCalculator calculator;
    private SubscriptionLookupService lookupService;

    @BeforeEach
    void setUp() {
        calculator = new SubscriptionCalculator(FIXED_IST_CLOCK);
        lookupService = new SubscriptionLookupService(calculator);
        lookupService.register(new Subscription(
                "SUB-101", "Aarav Sharma", "aarav@pharmacy.in",
                SubscriptionPlan.MONTHLY, LocalDateTime.of(2026, 11, 20, 14, 30)));
        lookupService.register(new Subscription(
                "SUB-102", "Diya Nair", "diya@pharmacy.in",
                SubscriptionPlan.QUARTERLY, LocalDateTime.of(2026, 8, 28, 9, 15)));
    }

    @Nested
    @DisplayName("1. Expiry, Days Remaining & Grace Period Tests")
    class TimelineTests {

        @Test
        @DisplayName("1a. Computes expiry dates across MONTHLY, QUARTERLY, ANNUAL including month-end")
        void testExpiryDates() {
            assertEquals(LocalDate.of(2026, 2, 28),
                    calculator.calculateExpiryDate(LocalDate.of(2026, 1, 31), SubscriptionPlan.MONTHLY));
            assertEquals(LocalDate.of(2026, 11, 28),
                    calculator.calculateExpiryDate(LocalDate.of(2026, 8, 28), SubscriptionPlan.QUARTERLY));
            assertEquals(LocalDate.of(2027, 12, 2),
                    calculator.calculateExpiryDate(LocalDate.of(2026, 12, 2), SubscriptionPlan.ANNUAL));
        }

        @Test
        @DisplayName("1b. Evaluates ACTIVE, EXPIRING_TODAY, IN_GRACE_PERIOD, and EXPIRED statuses")
        void testGracePeriodAndStatuses() {
            LocalDate expiry = LocalDate.of(2026, 12, 10);
            int graceDays = 5;

            assertEquals(5, calculator.daysRemaining(expiry, LocalDate.of(2026, 12, 5)));
            assertEquals(SubscriptionStatus.ACTIVE, calculator.determineStatus(expiry, graceDays, LocalDate.of(2026, 12, 5)));
            assertEquals(SubscriptionStatus.EXPIRING_TODAY, calculator.determineStatus(expiry, graceDays, expiry));
            assertEquals(-3, calculator.daysRemaining(expiry, LocalDate.of(2026, 12, 13)));
            assertEquals(SubscriptionStatus.IN_GRACE_PERIOD, calculator.determineStatus(expiry, graceDays, LocalDate.of(2026, 12, 15)));
            assertEquals(SubscriptionStatus.EXPIRED, calculator.determineStatus(expiry, graceDays, LocalDate.of(2026, 12, 16)));
        }
    }

    @Nested
    @DisplayName("2. IST <-> UTC Conversion Tests")
    class TimeZoneTests {

        @Test
        @DisplayName("2a. Converts IST +05:30 to UTC preserving the exact instant across midnight")
        void testIstToUtcAndBack() {
            LocalDateTime istNight = LocalDateTime.of(2026, 12, 2, 23, 30);
            ZonedDateTime utc = calculator.convertIstToUtc(istNight);

            assertEquals(ZoneOffset.UTC, utc.getOffset());
            assertEquals(LocalDateTime.of(2026, 12, 2, 18, 0), utc.toLocalDateTime());

            ZonedDateTime earlyIst = ZonedDateTime.of(2026, 12, 3, 2, 0, 0, 0, SubscriptionCalculator.IST_ZONE);
            ZonedDateTime earlyUtc = earlyIst.withZoneSameInstant(SubscriptionCalculator.UTC_ZONE);
            assertEquals(LocalDateTime.of(2026, 12, 2, 20, 30), earlyUtc.toLocalDateTime());
            assertEquals(earlyIst, calculator.convertUtcToIst(earlyUtc));
        }
    }

    @Nested
    @DisplayName("3. Optional Lookup & Custom Exception Tests")
    class OptionalLookupTests {

        @Test
        @DisplayName("3a. Optional lookup handles present, blank, and missing IDs without nulls")
        void testOptionalLookup() {
            LegacyNullLookupService legacy = new LegacyNullLookupService();
            assertNull(legacy.findEmailById("SUB-999"));

            assertTrue(lookupService.findById("  sub-101 ").isPresent());
            assertEquals("aarav@pharmacy.in", lookupService.findEmailById("SUB-101").orElseThrow());
            assertTrue(lookupService.findById(null).isEmpty());
            assertTrue(lookupService.findById("   ").isEmpty());
            assertTrue(lookupService.findEmailById("SUB-999").isEmpty());
        }

        @Test
        @DisplayName("3b. orElseThrow raises SubscriptionNotFoundException with missing ID")
        void testOrElseThrowCustomException() {
            SubscriptionNotFoundException ex = assertThrows(
                    SubscriptionNotFoundException.class,
                    () -> lookupService.getByIdOrThrow("SUB-404")
            );
            assertEquals("SUB-404", ex.getSubscriptionId());
            assertTrue(ex.getMessage().contains("SUB-404"));
            assertDoesNotThrow(() -> lookupService.getExpirySummaryOrThrow("SUB-102"));
        }
    }
}
