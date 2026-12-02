package com.filterengine.service;

import com.filterengine.model.Product;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ProductFilterEngine {

    public static Predicate<Product> inStock() {
        return Product::isInStock;
    }

    public static Predicate<Product> outOfStock() {
        return Predicate.not(Product::isInStock);
    }

    public static Predicate<Product> maxPrice(double ceiling) {
        return product -> product.getPrice() <= ceiling;
    }

    public static Predicate<Product> minPrice(double floor) {
        return product -> product.getPrice() >= floor;
    }

    public static Predicate<Product> hasCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category filter must not be blank.");
        }
        String normalized = category.trim();
        return product -> product.getCategory().equalsIgnoreCase(normalized);
    }

    @SafeVarargs
    public static Predicate<Product> composeAnd(Predicate<Product>... predicates) {
        Predicate<Product> combined = Objects::nonNull;
        if (predicates == null) {
            return combined;
        }
        for (Predicate<Product> next : predicates) {
            if (next != null) {
                combined = combined.and(next);
            }
        }
        return combined;
    }

    public List<Product> filter(List<Product> products, Predicate<Product> filter) {
        if (products == null) {
            throw new IllegalArgumentException("Products list must not be null.");
        }
        Predicate<Product> effective = Objects::nonNull;
        if (filter != null) {
            effective = effective.and(filter);
        }
        return products.stream()
                .filter(effective)
                .sorted(Comparator.comparingDouble(Product::getPrice).thenComparing(Product::getId))
                .toList();
    }

    public <R> List<R> filterAndTransform(List<Product> products,
                                          Predicate<Product> filter,
                                          Function<Product, R> transformer) {
        if (transformer == null) {
            throw new IllegalArgumentException("Transformer function must not be null.");
        }
        return filter(products, filter).stream()
                .map(transformer)
                .toList();
    }

    public <T> void printAll(List<T> items, Consumer<? super T> printer) {
        if (items == null || printer == null) {
            throw new IllegalArgumentException("Items and printer consumer must not be null.");
        }
        items.forEach(printer);
    }

    public Product findFirstOrDefault(List<Product> products,
                                      Predicate<Product> filter,
                                      Supplier<Product> fallbackSupplier) {
        if (fallbackSupplier == null) {
            throw new IllegalArgumentException("Fallback supplier must not be null.");
        }
        return filter(products, filter).stream()
                .findFirst()
                .orElseGet(fallbackSupplier);
    }

    public List<Product> getOrSupplyDefaults(List<Product> products,
                                             Supplier<List<Product>> defaultsSupplier) {
        if (defaultsSupplier == null) {
            throw new IllegalArgumentException("Defaults supplier must not be null.");
        }
        if (products == null || products.isEmpty()) {
            return defaultsSupplier.get();
        }
        return List.copyOf(products);
    }

    public static Function<Product, String> upperNameBadgeChain() {
        Function<Product, String> getName = Product::getName;
        Function<String, String> trimName = String::trim;
        Function<String, String> upperName = String::toUpperCase;
        Function<String, String> addTag = ProductFilterEngine::tagReady;
        return getName.andThen(trimName).andThen(upperName).andThen(addTag);
    }

    public static Function<Product, String> formattedUpperLabelChain() {
        Function<Product, String> labelFn = Product::formatLabel;
        Function<String, String> upperFn = String::toUpperCase;
        return upperFn.compose(labelFn);
    }

    public static Function<Product, Double> priceWithGstChain() {
        Function<Product, Double> basePrice = Product::getPrice;
        Function<Double, Double> withGst = ProductFilterEngine::applyTwelvePercentGst;
        return basePrice.andThen(withGst);
    }

    public static String tagReady(String name) {
        return "[READY] " + name;
    }

    public static double applyTwelvePercentGst(double basePrice) {
        return Math.round(basePrice * 1.12 * 100.0) / 100.0;
    }

    public static List<Product> defaultCatalog() {
        return List.of(
                new Product("P101", "Paracetamol 500mg", "Analgesic", 15.50, 120),
                new Product("P102", "Amoxicillin 250mg", "Antibiotic", 45.00, 60),
                new Product("P103", "Cetirizine 10mg", "Antihistamine", 12.00, 0),
                new Product("P104", "Ibuprofen 400mg", "Analgesic", 28.00, 40),
                new Product("P105", "Azithromycin 500mg", "Antibiotic", 89.50, 25),
                new Product("P106", "Atorvastatin 20mg", "Cardiology", 68.75, 0),
                new Product("P107", "Aspirin 75mg", "Analgesic", 18.00, 85),
                new Product("P108", "Vitamin D3 60K", "Supplement", 115.00, 30)
        );
    }
}
