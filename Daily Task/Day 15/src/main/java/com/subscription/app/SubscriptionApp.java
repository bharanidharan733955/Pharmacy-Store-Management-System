package com.subscription.app;

import com.subscription.exception.SubscriptionNotFoundException;
import com.subscription.model.Subscription;
import com.subscription.model.SubscriptionPlan;
import com.subscription.service.LegacyNullLookupService;
import com.subscription.service.SubscriptionCalculator;
import com.subscription.service.SubscriptionLookupService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;

public class SubscriptionApp {

    public static void main(String[] args) {
        SubscriptionCalculator calculator = new SubscriptionCalculator();
        SubscriptionLookupService lookupService = new SubscriptionLookupService(calculator);
        LegacyNullLookupService legacyService = new LegacyNullLookupService();

        LocalDate today = calculator.todayIst();
        List<Subscription> samples = List.of(
                new Subscription("SUB-101", "Aarav Sharma", "aarav@pharmacy.in",
                        SubscriptionPlan.MONTHLY, LocalDateTime.of(today.minusDays(10), java.time.LocalTime.of(14, 30))),
                new Subscription("SUB-102", "Diya Nair", "diya@pharmacy.in",
                        SubscriptionPlan.QUARTERLY, LocalDateTime.of(today.minusMonths(3).minusDays(4), java.time.LocalTime.of(9, 15))),
                new Subscription("SUB-103", "Rohan Verma", "rohan@pharmacy.in",
                        SubscriptionPlan.ANNUAL, LocalDateTime.of(today.minusYears(1).minusDays(20), java.time.LocalTime.of(22, 45)))
        );

        samples.forEach(lookupService::register);
        samples.forEach(legacyService::register);

        System.out.println("=== DAY 15: SUBSCRIPTION CALCULATOR (java.time) ===");
        for (Subscription sub : lookupService.findAll()) {
            SubscriptionCalculator.TimelineReport r = calculator.evaluate(sub);
            System.out.printf("  %s | Plan: %-9s | Start: %s | Expiry: %s | Grace End: %s | Days Left: %3d | Status: %s%n",
                    sub.subscriptionId(), sub.plan(), r.startDateIst(), r.expiryDateIst(),
                    r.gracePeriodEndIst(), r.daysRemaining(), r.status());
            System.out.printf("           IST Expiry: %s  <-->  UTC Expiry: %s%n",
                    r.expiryAtIst(), r.expiryAtUtc());
        }

        System.out.println("\n=== IST <-> UTC CONVERSION ===");
        LocalDateTime istInput = LocalDateTime.of(2026, 12, 2, 23, 30);
        ZonedDateTime utcConverted = calculator.convertIstToUtc(istInput);
        ZonedDateTime backToIst = calculator.convertUtcToIst(utcConverted);
        System.out.println("  IST Input : " + ZonedDateTime.of(istInput, SubscriptionCalculator.IST_ZONE));
        System.out.println("  UTC Output: " + utcConverted);
        System.out.println("  Round-Trip: " + backToIst);

        System.out.println("\n=== NULL-HEAVY LEGACY vs OPTIONAL LOOKUP REFACTOR ===");
        System.out.println("  Legacy findEmailById('SUB-999')    : " + legacyService.findEmailById("SUB-999"));
        System.out.println("  Optional findEmailById('SUB-101')  : " + lookupService.findEmailById("SUB-101").orElse("N/A"));
        System.out.println("  Optional findEmailById('SUB-999')  : " + lookupService.findEmailById("SUB-999").orElse("N/A"));
        System.out.println("  Valid getExpirySummaryOrThrow      : " + lookupService.getExpirySummaryOrThrow("sub-102"));

        try {
            lookupService.getByIdOrThrow("SUB-999");
        } catch (SubscriptionNotFoundException ex) {
            System.out.println("  orElseThrow caught custom exception: " + ex.getMessage());
        }
    }
}
