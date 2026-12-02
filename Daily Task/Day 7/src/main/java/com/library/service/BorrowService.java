package com.library.service;

import com.library.model.BorrowRecord;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class BorrowService {
    private final List<BorrowRecord> activeLoans = new ArrayList<>();
    private final List<BorrowRecord> overdueArchive = new ArrayList<>();

    public void addLoan(BorrowRecord record) {
        activeLoans.add(record);
    }

    public List<BorrowRecord> getActiveLoans() {
        return new ArrayList<>(activeLoans);
    }

    public List<BorrowRecord> getOverdueArchive() {
        return new ArrayList<>(overdueArchive);
    }

    public List<BorrowRecord> purgeOverdueItems(LocalDate referenceDate) {
        List<BorrowRecord> purged = new ArrayList<>();

        Iterator<BorrowRecord> iterator = activeLoans.iterator();
        while (iterator.hasNext()) {
            BorrowRecord record = iterator.next();

            if (record.isOverdue(referenceDate)) {

                iterator.remove();

                purged.add(record);
                overdueArchive.add(record);
            }
        }

        return purged;
    }

    public int getActiveLoanCount() {
        return activeLoans.size();
    }

    public int getOverdueArchiveCount() {
        return overdueArchive.size();
    }

    public void clearAll() {
        activeLoans.clear();
        overdueArchive.clear();
    }
}
