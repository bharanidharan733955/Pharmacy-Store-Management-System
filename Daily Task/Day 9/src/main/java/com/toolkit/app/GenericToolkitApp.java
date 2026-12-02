package com.toolkit.app;

import com.toolkit.generic.Box;
import com.toolkit.generic.GenericUtils;
import com.toolkit.generic.Pair;
import com.toolkit.generic.WildcardUtils;
import com.toolkit.io.ManagedResource;
import com.toolkit.io.ProductCsvReader;
import com.toolkit.model.Product;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Day 9 Console Showcase:
 * 1. Pair<K, V> & swap()
 * 2. Box<T extends Number>
 * 3. <T extends Comparable<T>> max()
 * 4. Wildcard Methods (?, ? extends, ? super / PECS)
 * 5. Reading products.csv with try-with-resources
 * 6. Custom AutoCloseable showing LIFO close order & suppressed exceptions
 */
public class GenericToolkitApp {

    public static void main(String[] args) {
        printBanner();

        demoPair();
        demoBoundedNumberBox();
        List<Product> products = demoReadProductsCsv();
        demoComparableMax(products);
        demoWildcardMethods(products);
        demoAutoCloseableOrder();

        System.out.println("================================================================================");
        System.out.println("   DAY 9 GENERIC TOOLKIT & TRY-WITH-RESOURCES DEMO COMPLETED                    ");
        System.out.println("================================================================================");
    }

    private static void printBanner() {
        System.out.println("================================================================================");
        System.out.println("   DAY 9: GENERIC TOOLKIT & TRY-WITH-RESOURCES / AUTOCLOSEABLE LAB             ");
        System.out.println("   Pair<K,V> | Box<T extends Number> | Comparable max() | PECS | products.csv  ");
        System.out.println("================================================================================\n");
    }

    private static void demoPair() {
        System.out.println("[1] PAIR<K, V>");
        System.out.println("--------------------------------------------------------------------------------");
        Pair<String, Double> medicinePrice = Pair.of("Paracetamol 500mg", 15.50);
        Pair<Double, String> swapped = medicinePrice.swap();
        Pair<Integer, String> batchLabel = new Pair<>(101, "BAT-2026-A");

        System.out.println("  Original Pair : " + medicinePrice);
        System.out.println("  Swapped Pair  : " + swapped);
        System.out.println("  Batch Pair    : " + batchLabel);
        System.out.println();
    }

    private static void demoBoundedNumberBox() {
        System.out.println("[2] BOX<T extends Number>");
        System.out.println("--------------------------------------------------------------------------------");
        Box<Integer> stockBox = new Box<>(240);
        Box<Double> priceBox = new Box<>(115.50);
        Box<Long> batchTotalBox = new Box<>(1500L);

        System.out.println("  Integer Box   : " + stockBox + " | isPositive=" + stockBox.isPositive());
        System.out.println("  Double Box    : " + priceBox + " | intValue=" + priceBox.intValue());
        System.out.println("  Long Box      : " + batchTotalBox);
        System.out.printf("  Cross-type add(stockBox + priceBox) = %.2f%n", stockBox.add(priceBox));
        System.out.println("  Note: Box<String> is prevented at compile time by <T extends Number>.");
        System.out.println();
    }

    private static List<Product> demoReadProductsCsv() {
        System.out.println("[3] READ products.csv WITH TRY-WITH-RESOURCES");
        System.out.println("--------------------------------------------------------------------------------");
        Path csvPath = resolveCsvPath();
        ProductCsvReader reader = new ProductCsvReader();
        try {
            List<Product> products = reader.readProducts(csvPath);
            System.out.println("  Loaded " + products.size() + " products from: " + csvPath);
            products.forEach(p -> System.out.println("    " + p));
            System.out.println();
            return products;
        } catch (IOException ex) {
            System.err.println("  [ERROR] Could not read products.csv: " + ex.getMessage());
            System.out.println();
            return List.of();
        }
    }

    private static void demoComparableMax(List<Product> products) {
        System.out.println("[4] GENERIC <T extends Comparable<T>> max()");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("  max(42, 99)                   = " + GenericUtils.max(42, 99));
        System.out.println("  max(\"Amoxicillin\", \"Zyrtec\")  = " + GenericUtils.max("Amoxicillin", "Zyrtec"));
        if (!products.isEmpty()) {
            Product highestPriced = GenericUtils.max(products);
            System.out.println("  Highest-priced Product        = " + highestPriced);
        }
        System.out.println();
    }

    private static void demoWildcardMethods(List<Product> products) {
        System.out.println("[5] WILDCARD METHODS (?, ? extends Number, ? super Integer / PECS)");
        System.out.println("--------------------------------------------------------------------------------");
        List<Integer> intQuantities = List.of(240, 120, 310);
        List<Double> unitPrices = products.stream().map(Product::getPrice).toList();

        System.out.printf("  sumNumbers(List<Integer>)   = %.2f%n", WildcardUtils.sumNumbers(intQuantities));
        System.out.printf("  sumNumbers(List<Double>)    = %.2f%n", WildcardUtils.sumNumbers(unitPrices));
        System.out.printf("  averageNumbers(prices)      = %.2f%n", WildcardUtils.averageNumbers(unitPrices));

        List<Number> numberSink = new ArrayList<>();
        WildcardUtils.appendIntegers(numberSink, 10, 20, 30);
        System.out.println("  appendIntegers -> List<Number> : " + WildcardUtils.formatAll(numberSink));

        List<Product> highValueSink = new ArrayList<>();
        int copied = WildcardUtils.copyMatching(products, highValueSink, p -> p.getPrice() >= 50.0);
        System.out.println("  PECS copyMatching (price >= 50): copied " + copied + " items -> "
                + highValueSink.stream().map(Product::getName).toList());
        System.out.println();
    }

    private static void demoAutoCloseableOrder() {
        System.out.println("[6] CUSTOM AutoCloseable CLOSE ORDER (LIFO) & SUPPRESSED EXCEPTIONS");
        System.out.println("--------------------------------------------------------------------------------");
        List<String> events = new ArrayList<>();
        try (ManagedResource r1 = new ManagedResource("R1-ConfigLoader", events);
             ManagedResource r2 = new ManagedResource("R2-CsvReader", events);
             ManagedResource r3 = new ManagedResource("R3-AuditChannel", events)) {
            r1.use("load");
            r2.use("parse");
            r3.use("flush");
        } catch (Exception ex) {
            System.err.println("  Unexpected close error: " + ex.getMessage());
        }

        System.out.println("  Lifecycle trace (notice reverse LIFO close: R3 -> R2 -> R1):");
        events.forEach(e -> System.out.println("    -> " + e));

        List<String> failLog = new ArrayList<>();
        try (ManagedResource a = new ManagedResource("Resource-A", failLog, true);
             ManagedResource b = new ManagedResource("Resource-B", failLog, true)) {
            a.use("step1");
            b.use("step2");
            throw new IllegalStateException("Primary body failure");
        } catch (Exception ex) {
            System.out.println("\n  Suppressed exceptions demo:");
            System.out.println("    Primary exception    : " + ex.getMessage());
            for (Throwable sup : ex.getSuppressed()) {
                System.out.println("    Suppressed on close  : " + sup.getMessage());
            }
        }
        System.out.println();
    }

    private static Path resolveCsvPath() {
        Path direct = Path.of("data", "products.csv");
        if (Files.exists(direct)) {
            return direct;
        }
        Path fromWorkspaceRoot = Path.of("Daily Task", "Day 9", "data", "products.csv");
        if (Files.exists(fromWorkspaceRoot)) {
            return fromWorkspaceRoot;
        }
        return direct;
    }
}
