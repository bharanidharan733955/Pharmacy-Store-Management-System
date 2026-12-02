package com.toolkit;

import com.toolkit.generic.Box;
import com.toolkit.generic.GenericUtils;
import com.toolkit.generic.Pair;
import com.toolkit.generic.WildcardUtils;
import com.toolkit.io.ManagedResource;
import com.toolkit.io.ProductCsvReader;
import com.toolkit.model.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 9 - Generic Toolkit & Try-With-Resources Unit Tests")
public class GenericToolkitTest {

    @Nested
    @DisplayName("1. Pair<K, V> Tests")
    class PairTests {

        @Test
        @DisplayName("1a. Pair stores key/value and supports swap()")
        void testPairAndSwap() {
            Pair<String, Integer> pair = Pair.of("Stock", 250);
            assertEquals("Stock", pair.getKey());
            assertEquals(250, pair.getValue());

            Pair<Integer, String> swapped = pair.swap();
            assertEquals(250, swapped.getKey());
            assertEquals("Stock", swapped.getValue());
        }

        @Test
        @DisplayName("1b. Pair equals and hashCode compare both key and value")
        void testPairEquality() {
            Pair<String, Double> p1 = new Pair<>("Paracetamol", 15.5);
            Pair<String, Double> p2 = Pair.of("Paracetamol", 15.5);
            Pair<String, Double> p3 = Pair.of("Amoxicillin", 45.0);

            assertEquals(p1, p2);
            assertEquals(p1.hashCode(), p2.hashCode());
            assertNotEquals(p1, p3);
        }
    }

    @Nested
    @DisplayName("2. Box<T extends Number> Tests")
    class BoxTests {

        @Test
        @DisplayName("2a. Box supports Number subtypes and cross-type arithmetic")
        void testNumberBoxOperations() {
            Box<Integer> intBox = new Box<>(40);
            Box<Double> doubleBox = new Box<>(12.5);

            assertEquals(40.0, intBox.doubleValue(), 0.001);
            assertEquals(12, doubleBox.intValue());
            assertEquals(52.5, intBox.add(doubleBox), 0.001);
            assertTrue(intBox.compareNumeric(doubleBox) > 0);
            assertTrue(intBox.isPositive());
        }

        @Test
        @DisplayName("2b. Box rejects null values and detects zero")
        void testBoxValidationAndZero() {
            Box<Double> zeroBox = new Box<>(0.0);
            assertTrue(zeroBox.isZero());
            assertFalse(zeroBox.isPositive());
            assertThrows(IllegalArgumentException.class, () -> new Box<Integer>(null));
        }
    }

    @Nested
    @DisplayName("3. <T extends Comparable<T>> max() Tests")
    class ComparableMaxTests {

        @Test
        @DisplayName("3a. Two-argument max works for Integer, String, and Product")
        void testTwoArgMax() {
            assertEquals(99, GenericUtils.max(42, 99));
            assertEquals("Zyrtec", GenericUtils.max("Amoxicillin", "Zyrtec"));

            Product cheap = new Product("P1", "Cetirizine", "Antihistamine", 12.0, 50);
            Product costly = new Product("P2", "Vitamin D3", "Supplement", 115.0, 20);
            assertEquals(costly, GenericUtils.max(cheap, costly));
        }

        @Test
        @DisplayName("3b. Collection max finds maximum element and rejects empty/null input")
        void testCollectionMax() {
            List<Integer> nums = List.of(15, 88, 42, 91, 7);
            assertEquals(91, GenericUtils.max(nums));
            assertThrows(IllegalArgumentException.class, () -> GenericUtils.<Integer>max(List.of()));
            assertThrows(IllegalArgumentException.class, () -> GenericUtils.<String>max(null, "abc"));
        }
    }

    @Nested
    @DisplayName("4. Wildcard Methods (PECS) Tests")
    class WildcardTests {

        @Test
        @DisplayName("4a. Upper-bounded (? extends Number) sums Integer and Double lists")
        void testUpperBoundedWildcard() {
            List<Integer> ints = List.of(10, 20, 30);
            List<Double> doubles = List.of(1.5, 2.5, 6.0);

            assertEquals(60.0, WildcardUtils.sumNumbers(ints), 0.001);
            assertEquals(10.0, WildcardUtils.sumNumbers(doubles), 0.001);
            assertEquals(20.0, WildcardUtils.averageNumbers(ints), 0.001);
            assertEquals(0.0, WildcardUtils.averageNumbers(List.of()), 0.001);
        }

        @Test
        @DisplayName("4b. Lower-bounded (? super Integer) and unbounded (?) work across Number and Object")
        void testLowerBoundedAndUnbounded() {
            List<Number> numbers = new ArrayList<>();
            List<Object> objects = new ArrayList<>();

            WildcardUtils.appendIntegers(numbers, 5, 10);
            WildcardUtils.appendIntegers(objects, 100, 200);

            assertEquals(List.of(5, 10), numbers);
            assertEquals(List.of("100", "200"), WildcardUtils.formatAll(objects));
        }

        @Test
        @DisplayName("4c. PECS copyMatching copies matching subtypes into supertype destination")
        void testPecsCopyMatching() {
            List<Integer> source = List.of(12, 45, 78, 90);
            List<Number> destination = new ArrayList<>();

            int copied = WildcardUtils.copyMatching(source, destination, n -> n >= 50);
            assertEquals(2, copied);
            assertEquals(List.of(78, 90), destination);
        }
    }

    @Nested
    @DisplayName("5. products.csv Try-With-Resources Reader Tests")
    class CsvReaderTests {

        @Test
        @DisplayName("5a. Reads sample products.csv cleanly and parses all fields")
        void testReadSampleProductsCsv() throws IOException {
            Path path = Files.exists(Path.of("data", "products.csv"))
                    ? Path.of("data", "products.csv")
                    : Path.of("Daily Task", "Day 9", "data", "products.csv");

            ProductCsvReader reader = new ProductCsvReader();
            List<Product> products = reader.readProducts(path);

            assertEquals(8, products.size());
            assertEquals("P101", products.get(0).getId());
            assertEquals("Paracetamol 500mg", products.get(0).getName());
            assertEquals("Vitamin D3 60K", GenericUtils.max(products).getName());
        }

        @Test
        @DisplayName("5b. Rejects malformed CSV row and handles missing file via IOException")
        void testMalformedAndMissingCsv() throws IOException {
            Path tempBad = Files.createTempFile("bad-products-", ".csv");
            try {
                Files.writeString(tempBad, "id,name,category,price,stock\nP1,OnlyThreeCols,Cat\n");
                ProductCsvReader reader = new ProductCsvReader();
                assertThrows(IllegalArgumentException.class, () -> reader.readProducts(tempBad));
                assertThrows(IOException.class, () -> reader.readProducts(Path.of("nonexistent-products-999.csv")));
            } finally {
                Files.deleteIfExists(tempBad);
            }
        }
    }

    @Nested
    @DisplayName("6. Custom AutoCloseable Close Order Tests")
    class AutoCloseableTests {

        @Test
        @DisplayName("6a. Try-with-resources closes resources in reverse declaration (LIFO) order")
        void testLifoCloseOrder() throws Exception {
            List<String> events = new ArrayList<>();
            ManagedResource ref1;
            ManagedResource ref2;
            ManagedResource ref3;

            try (ManagedResource r1 = new ManagedResource("R1", events);
                 ManagedResource r2 = new ManagedResource("R2", events);
                 ManagedResource r3 = new ManagedResource("R3", events)) {
                ref1 = r1;
                ref2 = r2;
                ref3 = r3;
                r1.use("read");
                r2.use("transform");
                r3.use("write");
            }

            assertTrue(ref1.isClosed());
            assertTrue(ref2.isClosed());
            assertTrue(ref3.isClosed());

            List<String> closeEvents = events.stream()
                    .filter(e -> e.startsWith("CLOSE:"))
                    .toList();
            assertEquals(List.of("CLOSE:R3", "CLOSE:R2", "CLOSE:R1"), closeEvents);
        }

        @Test
        @DisplayName("6b. Suppressed exceptions are captured in LIFO close order when try body throws")
        void testSuppressedExceptionsOnClose() {
            List<String> events = new ArrayList<>();

            Exception caught = assertThrows(IllegalStateException.class, () -> {
                try (ManagedResource r1 = new ManagedResource("First", events, true);
                     ManagedResource r2 = new ManagedResource("Second", events, true)) {
                    r1.use("op");
                    throw new IllegalStateException("Body failed");
                }
            });

            assertEquals("Body failed", caught.getMessage());
            Throwable[] suppressed = caught.getSuppressed();
            assertEquals(2, suppressed.length);
            assertTrue(suppressed[0].getMessage().contains("Second"));
            assertTrue(suppressed[1].getMessage().contains("First"));
            assertEquals(List.of("OPEN:First", "OPEN:Second", "USE:First:op", "CLOSE:Second", "CLOSE:First"), events);
        }
    }
}
