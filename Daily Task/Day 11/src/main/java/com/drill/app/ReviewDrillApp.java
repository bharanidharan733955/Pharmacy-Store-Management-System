package com.drill.app;

import com.drill.review.FlawedStudentService;
import com.drill.service.StudentService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Day 11 Console Runner:
 * Part A: Vague Prompt vs Specific Prompt Student POJO comparison.
 * Part B: Live verification of 6 StudentService review issues (before vs after fix).
 */
public class ReviewDrillApp {

    public static void main(String[] args) {
        printBanner();
        demoPojoComparison();
        demoServiceReviewIssues();
        System.out.println("====================================================================================");
        System.out.println("   DAY 11 PROMPT & REVIEW DRILL COMPLETED                                           ");
        System.out.println("====================================================================================");
    }

    private static void printBanner() {
        System.out.println("====================================================================================");
        System.out.println("   DAY 11: PROMPT & REVIEW DRILL (VAGUE vs SPECIFIC POJO + 6 SERVICE FIXES)         ");
        System.out.println("====================================================================================\n");
    }

    private static void demoPojoComparison() {
        System.out.println("[PART A] VAGUE PROMPT vs SPECIFIC PROMPT: STUDENT POJO COMPARISON");
        System.out.println("------------------------------------------------------------------------------------");

        List<String> externalList = new ArrayList<>(List.of("Core Java"));
        com.drill.vague.Student vague1 = new com.drill.vague.Student(-1, "   ", "not-an-email", 42.5, externalList);
        com.drill.vague.Student vague2 = new com.drill.vague.Student(-1, "   ", "not-an-email", 42.5, externalList);
        externalList.add("InjectedCourse");

        Set<com.drill.vague.Student> vagueSet = new HashSet<>();
        vagueSet.add(vague1);
        vagueSet.add(vague2);

        System.out.println("  [Vague POJO]");
        System.out.println("    Accepted invalid data : id=" + vague1.getId()
                + ", gpa=" + vague1.getGpa() + ", email='" + vague1.getEmail() + "'");
        System.out.println("    External list leaked  : " + vague1.getCourses());
        System.out.println("    HashSet dedup broken  : size=" + vagueSet.size() + " (expected 1)");
        System.out.println("    Default toString()    : " + vague1);

        System.out.println("\n  [Specific POJO]");
        try {
            new com.drill.specific.Student(-1, "Aarav", "bad-email", 42.5, List.of("Core Java"));
        } catch (IllegalArgumentException ex) {
            System.out.println("    Rejected invalid input: " + ex.getMessage());
        }

        List<String> mutableInput = new ArrayList<>(List.of("Core Java", "Collections"));
        com.drill.specific.Student spec1 =
                new com.drill.specific.Student(101, "Aarav Sharma", "AARAV@COLLEGE.EDU", 9.15, mutableInput);
        com.drill.specific.Student spec2 =
                new com.drill.specific.Student(101, "Aarav Sharma", "aarav@college.edu", 9.15, List.of("Core Java"));
        mutableInput.add("UnauthorizedMutation");

        Set<com.drill.specific.Student> specSet = new HashSet<>();
        specSet.add(spec1);
        specSet.add(spec2);

        System.out.println("    Normalized & safe     : " + spec1);
        System.out.println("    Defensively copied    : " + spec1.getCourses() + " (mutation blocked)");
        System.out.println("    HashSet dedup works   : size=" + specSet.size() + " (expected 1)");
        System.out.println();
    }

    private static void demoServiceReviewIssues() {
        System.out.println("[PART B] STUDENTSERVICE CODE REVIEW: 6 ISSUES FOUND & FIXED");
        System.out.println("------------------------------------------------------------------------------------");

        FlawedStudentService flawed = new FlawedStudentService();
        StudentService fixed = new StudentService();

        var s1 = new com.drill.specific.Student(101, "Aarav Sharma", "aarav@edu.in", 8.9);
        var s2 = new com.drill.specific.Student(102, "Diya Nair", "diya@edu.in", 4.5);
        var s3 = new com.drill.specific.Student(103, "Rohan Verma", "rohan@edu.in", 8.9);

        // Issue 1: Duplicate ID overwrite
        flawed.addStudent(s1);
        flawed.addStudent(new com.drill.specific.Student(101, "Impostor", "imp@edu.in", 5.0));
        fixed.addStudent(s1);
        String fix1Status;
        try {
            fixed.addStudent(new com.drill.specific.Student(101, "Impostor", "imp@edu.in", 5.0));
            fix1Status = "UNEXPECTED_ALLOW";
        } catch (IllegalArgumentException ex) {
            fix1Status = "Rejected (" + ex.getMessage() + ")";
        }
        System.out.println("  Issue #1 (Duplicate ID): Flawed list size=" + flawed.getAllStudents().size()
                + " | Fixed=" + fix1Status);

        // Issue 2: NPE on missing ID
        String flawed2;
        try {
            flawed2 = flawed.getUpperNameById(999);
        } catch (NullPointerException ex) {
            flawed2 = "NullPointerException";
        }
        String fixed2 = fixed.getUpperNameById(999).orElse("Optional.empty (safe)");
        System.out.println("  Issue #2 (Missing ID NPE): Flawed=" + flawed2 + " | Fixed=" + fixed2);

        // Issue 3: ConcurrentModificationException during removal
        var s4 = new com.drill.specific.Student(104, "Sneha Iyer", "sneha@edu.in", 7.8);
        flawed.addStudent(s2);
        flawed.addStudent(s3);
        flawed.addStudent(s4);
        fixed.addStudent(s2);
        fixed.addStudent(s3);
        String flawed3;
        try {
            flawed.removeBelowGpa(5.0);
            flawed3 = "No error";
        } catch (Exception ex) {
            flawed3 = ex.getClass().getSimpleName();
        }
        int removedCount = fixed.removeBelowGpa(5.0);
        System.out.println("  Issue #3 (Unsafe remove): Flawed=" + flawed3
                + " | Fixed removed=" + removedCount + " safely via Iterator.remove()");

        // Issue 4: Mutable list exposure
        flawed.getAllStudents().clear();
        String fixed4;
        try {
            fixed.getAllStudents().clear();
            fixed4 = "MUTABLE";
        } catch (UnsupportedOperationException ex) {
            fixed4 = "UnsupportedOperationException (unmodifiable copy)";
        }
        System.out.println("  Issue #4 (Mutable state): Flawed cleared to size=" + flawed.getAllStudents().size()
                + " | Fixed=" + fixed4);

        // Issue 5: Empty average NaN & Top-K out-of-bounds
        FlawedStudentService emptyFlawed = new FlawedStudentService();
        StudentService emptyFixed = new StudentService();
        String flawed5TopK;
        try {
            emptyFlawed.getTopPerformers(5);
            flawed5TopK = "OK";
        } catch (IndexOutOfBoundsException ex) {
            flawed5TopK = "IndexOutOfBoundsException";
        }
        System.out.println("  Issue #5 (Avg NaN & Top-K): Flawed avg=" + emptyFlawed.calculateAverageGpa()
                + ", top5=" + flawed5TopK
                + " | Fixed avg=" + emptyFixed.calculateAverageGpa()
                + ", top5(on 2 items)=" + fixed.getTopPerformers(5).stream().map(com.drill.specific.Student::getId).toList());

        // Issue 6: Case-sensitive & null search
        String flawed6Null;
        try {
            flawed.addStudent(s3);
            flawed6Null = String.valueOf(flawed.searchByName(null).size());
        } catch (NullPointerException ex) {
            flawed6Null = "NullPointerException";
        }
        int flawedCaseMatches = flawed.searchByName("rohan").size();
        int fixedCaseMatches = fixed.searchByName("  rohan  ").size();
        int fixedNullMatches = fixed.searchByName(null).size();
        System.out.println("  Issue #6 (Search bugs): Flawed(null)=" + flawed6Null
                + ", Flawed('rohan')=" + flawedCaseMatches
                + " | Fixed(null)=" + fixedNullMatches
                + ", Fixed('  rohan  ')=" + fixedCaseMatches);
        System.out.println();
    }
}
