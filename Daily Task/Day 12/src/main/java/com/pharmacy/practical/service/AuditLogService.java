package com.pharmacy.practical.service;

import com.pharmacy.practical.model.AuditRecord;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores guaranteed audit trail entries across purchase, quarantine, and POS billing flows.
 */
public class AuditLogService {

    private final List<AuditRecord> records = new ArrayList<>();

    public void record(String flowName, String outcome, String details) {
        records.add(new AuditRecord(flowName, outcome, details));
    }

    public List<AuditRecord> getAllRecords() {
        return Collections.unmodifiableList(records);
    }

    public int count() {
        return records.size();
    }
}

