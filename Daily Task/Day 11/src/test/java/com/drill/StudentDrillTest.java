package com.drill;

import com.drill.review.FlawedStudentService;
import com.drill.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 11 - Prompt & Review Drill Unit Tests")
public class StudentDrillTest {

    @Nested
    @DisplayName("1. Vague vs Specific Student POJO Comparison")
    class PojoComparisonTests {

        @Test
        @DisplayName("1a. Vague Student accepts invalid values, leaks mutable list, and fails HashSet equality")
        void testVaguePojoWeaknesses() {
            List<String> external = new ArrayList<>(List.of("Java"));
            com.drill.vague.Student s1 = new com.drill.vague.Student(-5, "", "bad", 99.0, external);
            com.drill.vague.Student s2 = new com.drill.vague.Student(-5, "", "bad", 99.0, external);
            external.add("Mutated");

            Set<com.drill.vague.Student> set = new HashSet<>();
            set.add(s1);
            set.add(s2);

            assertEquals(99.0, s1.getGpa());
            assertEquals(2, s1.getCourses().size());
            assertEquals(2, set.size(), "Missing equals/hashCode causes duplicate HashSet entries");
        }

        @Test
        @DisplayName("1b. Specific Student enforces validation, defensive copies, equals/hashCode, and Comparable")
        void testSpecificPojoHardening() {
            assertThrows(IllegalArgumentException.class,
                    () -> new com.drill.specific.Student(0, "Aarav", "a@b.com", 8.0));
            assertThrows(IllegalArgumentException.class,
                    () -> new com.drill.specific.Student(1, "  ", "a@b.com", 8.0));
            assertThrows(IllegalArgumentException.class,
                    () -> new com.drill.specific.Student(1, "Aarav", "invalid-email", 8.0));
            assertThrows(IllegalArgumentException.class,
                    () -> new com.drill.specific.Student(1, "Aarav", "a@b.com", 10.5));

            List<String> input = new ArrayList<>(List.of("Java"));
            com.drill.specific.Student s1 =
                    new com.drill.specific.Student(101, "Aarav", "AARAV@EDU.IN", 9.0, input);
            input.add("Unauthorized");

            assertEquals("aarav@edu.in", s1.getEmail());
            assertEquals(List.of("Java"), s1.getCourses());
            assertThrows(UnsupportedOperationException.class, () -> s1.getCourses().add("Hack"));

            com.drill.specific.Student s2 =
                    new com.drill.specific.Student(101, "Aarav", "aarav@edu.in", 9.0);
            assertEquals(s1, s2);
            assertEquals(s1.hashCode(), s2.hashCode());
            assertTrue(s1.compareTo(new com.drill.specific.Student(102, "Diya", "d@e.in", 8.0)) < 0);
        }
    }

    @Nested
    @DisplayName("2. StudentService Review: 6 Issues Reproduced vs Fixed")
    class ServiceReviewTests {

        private FlawedStudentService flawed;
        private StudentService fixed;

        @BeforeEach
        void setUp() {
            flawed = new FlawedStudentService();
            fixed = new StudentService();

            var s1 = new com.drill.specific.Student(101, "Aarav Sharma", "aarav@edu.in", 9.0);
            var s2 = new com.drill.specific.Student(102, "Diya Nair", "diya@edu.in", 4.2);
            var s3 = new com.drill.specific.Student(103, "Rohan Verma", "rohan@edu.in", 9.0);
            var s4 = new com.drill.specific.Student(104, "Sneha Iyer", "sneha@edu.in", 7.8);

            for (var s : List.of(s1, s2, s3, s4)) {
                flawed.addStudent(s);
                fixed.addStudent(s);
            }
        }

        @Test
        @DisplayName("Issue #1: Duplicate ID rejected cleanly in fixed service")
        void testIssue1DuplicateIdGuard() {
            var dup = new com.drill.specific.Student(101, "Clone", "clone@edu.in", 6.0);
            flawed.addStudent(dup);
            assertEquals(5, flawed.getAllStudents().size(), "Flawed service silently added duplicate row");

            assertThrows(IllegalArgumentException.class, () -> fixed.addStudent(dup));
            assertEquals(4, fixed.count());
        }

        @Test
        @DisplayName("Issue #2: Missing lookup returns Optional.empty instead of throwing NPE")
        void testIssue2MissingLookupOptional() {
            assertThrows(NullPointerException.class, () -> flawed.getUpperNameById(999));
            assertTrue(fixed.findById(999).isEmpty());
            assertTrue(fixed.getUpperNameById(999).isEmpty());
            assertEquals("AARAV SHARMA", fixed.getUpperNameById(101).orElseThrow());
        }

        @Test
        @DisplayName("Issue #3: Iterator.remove prevents ConcurrentModificationException")
        void testIssue3SafeRemoval() {
            assertThrows(ConcurrentModificationException.class, () -> flawed.removeBelowGpa(5.0));

            int removed = fixed.removeBelowGpa(5.0);
            assertEquals(1, removed);
            assertEquals(3, fixed.count());
            assertTrue(fixed.findById(102).isEmpty());
        }

        @Test
        @DisplayName("Issue #4: getAllStudents returns unmodifiable defensive copy")
        void testIssue4DefensiveCollectionCopy() {
            flawed.getAllStudents().clear();
            assertEquals(0, flawed.getAllStudents().size());

            assertThrows(UnsupportedOperationException.class, () -> fixed.getAllStudents().clear());
            assertEquals(4, fixed.count());
        }

        @Test
        @DisplayName("Issue #5: Empty average returns 0.0 and Top-K clamps safely with tie-breaker")
        void testIssue5AverageAndTopPerformers() {
            FlawedStudentService emptyFlawed = new FlawedStudentService();
            StudentService emptyFixed = new StudentService();

            assertTrue(Double.isNaN(emptyFlawed.calculateAverageGpa()));
            assertThrows(IndexOutOfBoundsException.class, () -> emptyFlawed.getTopPerformers(5));

            assertEquals(0.0, emptyFixed.calculateAverageGpa(), 0.001);
            assertTrue(emptyFixed.getTopPerformers(5).isEmpty());

            List<com.drill.specific.Student> top = fixed.getTopPerformers(10);
            assertEquals(4, top.size());
            assertEquals(101, top.get(0).getId());
            assertEquals(103, top.get(1).getId());
            assertEquals(104, top.get(2).getId());
            assertEquals(102, top.get(3).getId());
        }

        @Test
        @DisplayName("Issue #6: Name search handles null/blank safely and matches case-insensitively")
        void testIssue6SafeCaseInsensitiveSearch() {
            assertThrows(NullPointerException.class, () -> flawed.searchByName(null));
            assertEquals(0, flawed.searchByName("aarav").size());

            assertTrue(fixed.searchByName(null).isEmpty());
            assertTrue(fixed.searchByName("   ").isEmpty());
            assertEquals(1, fixed.searchByName("  AARAV ").size());
        }
    }
}
