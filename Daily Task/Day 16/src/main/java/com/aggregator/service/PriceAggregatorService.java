package com.aggregator.service;

import com.aggregator.model.SupplierQuote;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PriceAggregatorService {

    public record AggregationResult(
            String modeName,
            List<SupplierQuote> quotes,
            Optional<SupplierQuote> bestQuote,
            long elapsedMs
    ) {
    }

    public AggregationResult fetchSequentially(List<SupplierClient> suppliers, String productName) {
        validateInputs(suppliers, productName);
        long startNs = System.nanoTime();
        List<SupplierQuote> quotes = new ArrayList<>(suppliers.size());
        for (SupplierClient supplier : suppliers) {
            try {
                quotes.add(supplier.fetchQuote(productName));
            } catch (RuntimeException ex) {
                quotes.add(SupplierQuote.fallbackQuote(supplier.getSupplierName(), productName, ex.getMessage()));
            }
        }
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
        return new AggregationResult("Sequential", List.copyOf(quotes), findLowestAvailable(quotes), elapsedMs);
    }

    public AggregationResult fetchWithExecutorService(List<SupplierClient> suppliers, String productName) {
        validateInputs(suppliers, productName);
        long startNs = System.nanoTime();
        List<SupplierQuote> quotes = new ArrayList<>(suppliers.size());

        try (ExecutorService executor = Executors.newFixedThreadPool(suppliers.size())) {
            List<Callable<SupplierQuote>> tasks = suppliers.stream()
                    .<Callable<SupplierQuote>>map(supplier -> () -> supplier.fetchQuote(productName))
                    .toList();

            List<Future<SupplierQuote>> futures = executor.invokeAll(tasks);
            for (int i = 0; i < futures.size(); i++) {
                SupplierClient supplier = suppliers.get(i);
                try {
                    quotes.add(futures.get(i).get());
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    quotes.add(SupplierQuote.fallbackQuote(
                            supplier.getSupplierName(), productName, cause.getMessage()));
                }
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("ExecutorService aggregation interrupted", ex);
        }

        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
        return new AggregationResult(
                "ExecutorService + Callable",
                List.copyOf(quotes),
                findLowestAvailable(quotes),
                elapsedMs
        );
    }

    public AggregationResult fetchWithCompletableFuture(List<SupplierClient> suppliers, String productName) {
        validateInputs(suppliers, productName);
        long startNs = System.nanoTime();

        try (ExecutorService executor = Executors.newFixedThreadPool(suppliers.size())) {
            List<CompletableFuture<SupplierQuote>> futures = suppliers.stream()
                    .map(supplier -> CompletableFuture
                            .supplyAsync(() -> supplier.fetchQuote(productName), executor)
                            .exceptionally(ex -> {
                                Throwable root = ex.getCause() != null ? ex.getCause() : ex;
                                return SupplierQuote.fallbackQuote(
                                        supplier.getSupplierName(), productName, root.getMessage());
                            }))
                    .toList();

            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();

            List<SupplierQuote> quotes = futures.stream()
                    .map(CompletableFuture::join)
                    .toList();

            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
            return new AggregationResult(
                    "CompletableFuture.allOf",
                    quotes,
                    findLowestAvailable(quotes),
                    elapsedMs
            );
        }
    }

    private Optional<SupplierQuote> findLowestAvailable(List<SupplierQuote> quotes) {
        return quotes.stream()
                .filter(SupplierQuote::available)
                .min(Comparator.comparingDouble(SupplierQuote::price));
    }

    private void validateInputs(List<SupplierClient> suppliers, String productName) {
        if (suppliers == null || suppliers.isEmpty()) {
            throw new IllegalArgumentException("Suppliers list must not be null or empty.");
        }
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank.");
        }
    }
}
