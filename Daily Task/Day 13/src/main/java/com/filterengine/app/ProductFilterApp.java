package com.filterengine.app;

import com.filterengine.model.Product;
import com.filterengine.service.ProductFilterEngine;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ProductFilterApp {

    public static void main(String[] args) {
        ProductFilterEngine engine = new ProductFilterEngine();

        Supplier<List<Product>> catalogSupplier = ProductFilterEngine::defaultCatalog;
        Supplier<Product> defaultFallback = Product::createDefault;
        Supplier<Product> emptyConstructorDefault = Product::new;

        List<Product> catalog = engine.getOrSupplyDefaults(List.of(), catalogSupplier);

        Consumer<String> linePrinter = System.out::println;
        Consumer<Product> auditPrinter = ((Consumer<Product>) ProductFilterApp::recordAudit)
                .andThen(System.out::println);

        System.out.println("=== DAY 13: PRODUCT FILTER ENGINE ===");

        Predicate<Product> inStockAnalgesicUnder25 = ProductFilterEngine.composeAnd(
                ProductFilterEngine.inStock(),
                ProductFilterEngine.hasCategory("Analgesic"),
                ProductFilterEngine.maxPrice(25.0)
        );
        System.out.println("\n[1] Composed Predicate (inStock AND Analgesic AND price <= 25):");
        List<Product> cheapAnalgesics = engine.filter(catalog, inStockAnalgesicUnder25);
        engine.printAll(cheapAnalgesics, auditPrinter);

        Predicate<Product> inStockOrCheap = ProductFilterEngine.inStock()
                .and(ProductFilterEngine.hasCategory("Antibiotic")
                        .or(ProductFilterEngine.hasCategory("Supplement")))
                .and(ProductFilterEngine.minPrice(40.0));
        System.out.println("\n[2] Function Chain (andThen): upperNameBadgeChain");
        List<String> badges = engine.filterAndTransform(
                catalog,
                inStockOrCheap,
                ProductFilterEngine.upperNameBadgeChain()
        );
        engine.printAll(badges, linePrinter);

        System.out.println("\n[3] Function Chain (compose): formattedUpperLabelChain");
        Function<Product, String> upperLabels = ProductFilterEngine.formattedUpperLabelChain();
        List<String> outOfStockLabels = engine.filterAndTransform(
                catalog,
                ProductFilterEngine.outOfStock(),
                upperLabels
        );
        engine.printAll(outOfStockLabels, linePrinter);

        System.out.println("\n[4] Function Chain (priceWithGstChain):");
        Function<Product, Double> gstChain = ProductFilterEngine.priceWithGstChain();
        List<Double> gstPrices = engine.filterAndTransform(catalog, ProductFilterEngine.inStock(), gstChain);
        engine.printAll(gstPrices, System.out::println);

        System.out.println("\n[5] Supplier Defaults (no-match fallback):");
        Product missingMatch = engine.findFirstOrDefault(
                catalog,
                ProductFilterEngine.hasCategory("Oncology"),
                defaultFallback
        );
        System.out.println("  Default via Product::createDefault -> " + missingMatch);
        System.out.println("  Default via Product::new           -> " + emptyConstructorDefault.get());
    }

    private static void recordAudit(Product product) {
        System.out.print("  [SELECTED] ");
    }
}
