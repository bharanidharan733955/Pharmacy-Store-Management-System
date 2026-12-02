package com.filterengine;

import com.filterengine.model.Product;
import com.filterengine.service.ProductFilterEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 13 - Product Filter Engine Tests")
public class ProductFilterEngineTest {

    private ProductFilterEngine engine;
    private List<Product> catalog;

    @BeforeEach
    void setUp() {
        engine = new ProductFilterEngine();
        catalog = ProductFilterEngine.defaultCatalog();
    }

    @Nested
    @DisplayName("1. Composed Predicate Tests")
    class PredicateTests {

        @Test
        @DisplayName("1a. Filters by composed inStock + category + maxPrice predicates")
        void testComposedAndPredicate() {
            Predicate<Product> rule = ProductFilterEngine.composeAnd(
                    ProductFilterEngine.inStock(),
                    ProductFilterEngine.hasCategory("Analgesic"),
                    ProductFilterEngine.maxPrice(20.0)
            );
            List<Product> matches = engine.filter(catalog, rule);
            assertEquals(2, matches.size());
            assertEquals("P101", matches.get(0).getId());
            assertEquals("P107", matches.get(1).getId());
        }

        @Test
        @DisplayName("1b. Supports OR and Predicate.not(Product::isInStock) composition")
        void testOrAndNegatePredicate() {
            Predicate<Product> outOfStock = ProductFilterEngine.outOfStock();
            List<Product> depleted = engine.filter(catalog, outOfStock);
            assertEquals(2, depleted.size());
            assertTrue(depleted.stream().map(Product::getId).toList().containsAll(List.of("P103", "P106")));

            Predicate<Product> cardOrSupp = ProductFilterEngine.hasCategory("Cardiology")
                    .or(ProductFilterEngine.hasCategory("Supplement"));
            List<Product> result = engine.filter(catalog, cardOrSupp.and(ProductFilterEngine.inStock()));
            assertEquals(1, result.size());
            assertEquals("P108", result.get(0).getId());
        }
    }

    @Nested
    @DisplayName("2. Function Chain Tests")
    class FunctionChainTests {

        @Test
        @DisplayName("2a. Executes andThen chain for upper-case ready badges")
        void testAndThenChain() {
            List<String> badges = engine.filterAndTransform(
                    catalog,
                    ProductFilterEngine.hasCategory("Analgesic").and(ProductFilterEngine.maxPrice(20.0)),
                    ProductFilterEngine.upperNameBadgeChain()
            );
            assertEquals(List.of("[READY] PARACETAMOL 500MG", "[READY] ASPIRIN 75MG"), badges);
        }

        @Test
        @DisplayName("2b. Executes compose chain and GST calculation chain")
        void testComposeAndPriceChain() {
            Function<Product, String> upperLabels = ProductFilterEngine.formattedUpperLabelChain();
            List<String> outLabels = engine.filterAndTransform(
                    catalog,
                    ProductFilterEngine.outOfStock(),
                    upperLabels
            );
            assertEquals(2, outLabels.size());
            assertTrue(outLabels.get(0).contains("CETIRIZINE 10MG"));

            List<Double> gstPrices = engine.filterAndTransform(
                    catalog,
                    ProductFilterEngine.hasCategory("Supplement"),
                    ProductFilterEngine.priceWithGstChain()
            );
            assertEquals(List.of(128.80), gstPrices);
        }
    }

    @Nested
    @DisplayName("3. Consumer & Supplier Tests")
    class ConsumerAndSupplierTests {

        @Test
        @DisplayName("3a. Consumer method reference and chaining capture all filtered items")
        void testConsumerMethodReference() {
            List<String> captured = new ArrayList<>();
            Consumer<String> collector = captured::add;

            List<String> names = engine.filterAndTransform(
                    catalog,
                    ProductFilterEngine.hasCategory("Antibiotic"),
                    Product::getName
            );
            engine.printAll(names, collector);
            assertEquals(List.of("Amoxicillin 250mg", "Azithromycin 500mg"), captured);
        }

        @Test
        @DisplayName("3b. Supplier method references provide fallback Product and default catalog")
        void testSupplierDefaults() {
            Supplier<Product> fallback = Product::createDefault;
            Supplier<Product> emptyCtor = Product::new;
            Supplier<List<Product>> catalogSupplier = ProductFilterEngine::defaultCatalog;

            Product match = engine.findFirstOrDefault(
                    catalog,
                    ProductFilterEngine.hasCategory("NonExistent"),
                    fallback
            );
            assertEquals("P-DEF", match.getId());
            assertEquals("P000", emptyCtor.get().getId());
            assertEquals(8, engine.getOrSupplyDefaults(List.of(), catalogSupplier).size());
        }
    }
}
