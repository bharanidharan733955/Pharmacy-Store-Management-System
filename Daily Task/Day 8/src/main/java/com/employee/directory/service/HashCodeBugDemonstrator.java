package com.employee.directory.service;

import com.employee.directory.model.BuggyEmployeeKey;
import com.employee.directory.model.FixedEmployeeKey;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class HashCodeBugDemonstrator {

    public record BugDiagnosis(
            boolean keysAreEqual,
            int key1HashCode,
            int key2HashCode,
            boolean hashCodesMatch,
            int simulatedBucketKey1,
            int simulatedBucketKey2,
            String mapPutValue,
            String mapGetValueWithKey2,
            int setSizeAfterAddingBoth,
            boolean isBugDemonstrated
    ) {}

    public record FixDiagnosis(
            boolean keysAreEqual,
            int key1HashCode,
            int key2HashCode,
            boolean hashCodesMatch,
            int simulatedBucketKey1,
            int simulatedBucketKey2,
            String mapPutValue,
            String mapGetValueWithKey2,
            int setSizeAfterAddingBoth,
            boolean isFixConfirmed
    ) {}

    public static int calculateBucketIndex(int hashCode, int capacity) {
        int h = hashCode ^ (hashCode >>> 16);
        return (capacity - 1) & h;
    }

    public BugDiagnosis demonstrateMissingHashCodeBug() {
        int empId = 101;
        String dept = "PHARMACY";

        BuggyEmployeeKey key1 = new BuggyEmployeeKey(empId, dept);
        BuggyEmployeeKey key2 = new BuggyEmployeeKey(empId, dept);

        boolean areEqual = key1.equals(key2);
        int hash1 = key1.hashCode();
        int hash2 = key2.hashCode();
        boolean hashesMatch = (hash1 == hash2);

        int bucket1 = calculateBucketIndex(hash1, 16);
        int bucket2 = calculateBucketIndex(hash2, 16);

        Map<BuggyEmployeeKey, String> map = new HashMap<>();
        String payload = "Dr. Alice Morgan - Lead Pharmacist";
        map.put(key1, payload);

        String retrieved = map.get(key2);

        Set<BuggyEmployeeKey> set = new HashSet<>();
        set.add(key1);
        set.add(key2);

        boolean bugOccurred = areEqual && !hashesMatch && retrieved == null && set.size() == 2;

        return new BugDiagnosis(
                areEqual,
                hash1,
                hash2,
                hashesMatch,
                bucket1,
                bucket2,
                payload,
                retrieved,
                set.size(),
                bugOccurred
        );
    }

    public FixDiagnosis demonstrateFixedHashCode() {
        int empId = 101;
        String dept = "PHARMACY";

        FixedEmployeeKey key1 = new FixedEmployeeKey(empId, dept);
        FixedEmployeeKey key2 = new FixedEmployeeKey(empId, dept);

        boolean areEqual = key1.equals(key2);
        int hash1 = key1.hashCode();
        int hash2 = key2.hashCode();
        boolean hashesMatch = (hash1 == hash2);

        int bucket1 = calculateBucketIndex(hash1, 16);
        int bucket2 = calculateBucketIndex(hash2, 16);

        Map<FixedEmployeeKey, String> map = new HashMap<>();
        String payload = "Dr. Alice Morgan - Lead Pharmacist";
        map.put(key1, payload);

        String retrieved = map.get(key2);

        map.put(key2, "Dr. Alice Morgan - Promoted");

        Set<FixedEmployeeKey> set = new HashSet<>();
        boolean addedFirst = set.add(key1);
        boolean addedSecond = set.add(key2);

        boolean fixValid = areEqual && hashesMatch && retrieved != null
                && bucket1 == bucket2 && set.size() == 1 && !addedSecond && addedFirst;

        return new FixDiagnosis(
                areEqual,
                hash1,
                hash2,
                hashesMatch,
                bucket1,
                bucket2,
                payload,
                retrieved,
                set.size(),
                fixValid
        );
    }
}
