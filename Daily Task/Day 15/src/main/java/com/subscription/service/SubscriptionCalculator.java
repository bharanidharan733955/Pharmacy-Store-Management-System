package com.subscription.service;

import com.subscription.model.Subscription;
import com.subscription.model.SubscriptionPlan;
import com.subscription.model.SubscriptionStatus;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

public class SubscriptionCalculator {

    public static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    public static final ZoneId UTC_ZONE = ZoneOffset.UTC;

    public record TimelineReport(
            String subscriptionId,
            LocalDate startDateIst,
            LocalDate expiryDateIst,
            LocalDate gracePeriodEndIst,
            long daysRemaining,
            SubscriptionStatus status,
            ZonedDateTime expiryAtIst,
            ZonedDateTime expiryAtUtc
    ) {
    }

    private final Clock clock;

    public SubscriptionCalculator() {
        this(Clock.system(IST_ZONE));
    }

    public SubscriptionCalculator(Clock clock) {
        this.clock = clock;
    }

    public LocalDate todayIst() {
        return LocalDate.now(clock);
    }

    public LocalDate calculateExpiryDate(LocalDate startDate, SubscriptionPlan plan) {
        if (startDate == null || plan == null) {
            throw new IllegalArgumentException("Start date and plan must not be null.");
        }
        return startDate.plus(plan.getDuration());
    }

    public LocalDate calculateGracePeriodEnd(LocalDate expiryDate, int graceDays) {
        if (expiryDate == null) {
            throw new IllegalArgumentException("Expiry date must not be null.");
        }
        if (graceDays < 0) {
            throw new IllegalArgumentException("Grace days cannot be negative.");
        }
        return expiryDate.plusDays(graceDays);
    }

    public long daysRemaining(LocalDate expiryDate, LocalDate referenceDate) {
        if (expiryDate == null || referenceDate == null) {
            throw new IllegalArgumentException("Dates must not be null.");
        }
        return ChronoUnit.DAYS.between(referenceDate, expiryDate);
    }

    public SubscriptionStatus determineStatus(LocalDate expiryDate, int graceDays, LocalDate referenceDate) {
        long remaining = daysRemaining(expiryDate, referenceDate);
        if (remaining > 0) {
            return SubscriptionStatus.ACTIVE;
        }
        if (remaining == 0) {
            return SubscriptionStatus.EXPIRING_TODAY;
        }
        LocalDate graceEnd = calculateGracePeriodEnd(expiryDate, graceDays);
        if (!referenceDate.isAfter(graceEnd)) {
            return SubscriptionStatus.IN_GRACE_PERIOD;
        }
        return SubscriptionStatus.EXPIRED;
    }

    public ZonedDateTime convertIstToUtc(LocalDateTime istLocalDateTime) {
        if (istLocalDateTime == null) {
            throw new IllegalArgumentException("IST LocalDateTime must not be null.");
        }
        return ZonedDateTime.of(istLocalDateTime, IST_ZONE).withZoneSameInstant(UTC_ZONE);
    }

    public ZonedDateTime convertUtcToIst(ZonedDateTime utcDateTime) {
        if (utcDateTime == null) {
            throw new IllegalArgumentException("UTC ZonedDateTime must not be null.");
        }
        return utcDateTime.withZoneSameInstant(IST_ZONE);
    }

    public TimelineReport evaluate(Subscription subscription) {
        return evaluate(subscription, todayIst());
    }

    public TimelineReport evaluate(Subscription subscription, LocalDate referenceDateIst) {
        if (subscription == null) {
            throw new IllegalArgumentException("Subscription must not be null.");
        }
        LocalDate startDate = subscription.startedAtIst().toLocalDate();
        LocalDate expiryDate = calculateExpiryDate(startDate, subscription.plan());
        int graceDays = subscription.plan().getDefaultGraceDays();
        LocalDate graceEnd = calculateGracePeriodEnd(expiryDate, graceDays);
        long remaining = daysRemaining(expiryDate, referenceDateIst);
        SubscriptionStatus status = determineStatus(expiryDate, graceDays, referenceDateIst);

        ZonedDateTime expiryIst = ZonedDateTime.of(
                subscription.startedAtIst().plus(subscription.plan().getDuration()),
                IST_ZONE
        );
        ZonedDateTime expiryUtc = expiryIst.withZoneSameInstant(UTC_ZONE);

        return new TimelineReport(
                subscription.subscriptionId(),
                startDate,
                expiryDate,
                graceEnd,
                remaining,
                status,
                expiryIst,
                expiryUtc
        );
    }
}
