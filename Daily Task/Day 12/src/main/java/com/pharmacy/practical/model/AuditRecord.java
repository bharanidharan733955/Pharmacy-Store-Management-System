package com.pharmacy.practical.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable audit trail entry recorded in finally blocks across core workflows.
 */
public final class AuditRecord {

    private final LocalDateTime timestamp;
    private final String flowName;
    private final String outcome;
    private final String details;

    public AuditRecord(String flowName, String outcome, String details) {
        this.timestamp = LocalDateTime.now();
        this.flowName = flowName;
        this.outcome = outcome;
        this.details = details;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFlowName() {
        return flowName;
    }

    public String getOutcome() {
        return outcome;
    }

    public String getDetails() {
        return details;
    }

    @Override
    public String toString() {
        String ts = timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        return String.format("[%s] %-16s | %-8s | %s", ts, flowName, outcome, details);
    }
}

