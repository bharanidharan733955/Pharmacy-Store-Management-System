package com.subscription.model;

import java.time.Period;

public enum SubscriptionPlan {

    MONTHLY(Period.ofMonths(1), 3),
    QUARTERLY(Period.ofMonths(3), 7),
    ANNUAL(Period.ofYears(1), 15);

    private final Period duration;
    private final int defaultGraceDays;

    SubscriptionPlan(Period duration, int defaultGraceDays) {
        this.duration = duration;
        this.defaultGraceDays = defaultGraceDays;
    }

    public Period getDuration() {
        return duration;
    }

    public int getDefaultGraceDays() {
        return defaultGraceDays;
    }
}
