package com.aggregator.app;

import com.aggregator.model.SupplierQuote;
import com.aggregator.service.PriceAggregatorService;
import com.aggregator.service.SupplierClient;

import java.util.List;

public class PriceAggregatorApp {

    public static void main(String[] args) {
        String medicine = "Amoxicillin 250mg";

        List<SupplierClient> healthySuppliers = List.of(
                new SupplierClient("Apex Pharma", 1_100L, 44.50),
                new SupplierClient("MedLife Dist", 1_500L, 41.20),
                new SupplierClient("CarePlus Hub", 1_900L, 46.80)
        );

        List<SupplierClient> suppliersWithOneFailure = List.of(
                new SupplierClient("Apex Pharma", 1_100L, 44.50),
                new SupplierClient("MedLife Dist", 1_200L, 41.20, true),
                new SupplierClient("CarePlus Hub", 1_700L, 46.80)
        );

        PriceAggregatorService aggregator = new PriceAggregatorService();

        System.out.println("=== DAY 16: PRICE AGGREGATOR (" + medicine + ") ===");

        var seqResult = aggregator.fetchSequentially(healthySuppliers, medicine);
        printQuotes(seqResult);

        var execResult = aggregator.fetchWithExecutorService(healthySuppliers, medicine);
        printQuotes(execResult);

        var cfHealthyResult = aggregator.fetchWithCompletableFuture(healthySuppliers, medicine);
        printQuotes(cfHealthyResult);

        var cfFailureResult = aggregator.fetchWithCompletableFuture(suppliersWithOneFailure, medicine);
        printQuotes(new PriceAggregatorService.AggregationResult(
                "CompletableFuture.allOf + exceptionally",
                cfFailureResult.quotes(),
                cfFailureResult.bestQuote(),
                cfFailureResult.elapsedMs()
        ));

        System.out.println("\n=== TIMING COMPARISON TABLE ===");
        System.out.println("+---------------------------------------+-------------+------------------------+");
        System.out.println("| Execution Strategy                    | Elapsed ms  | Best Available Quote   |");
        System.out.println("+---------------------------------------+-------------+------------------------+");
        printSummaryRow(seqResult);
        printSummaryRow(execResult);
        printSummaryRow(cfHealthyResult);
        printSummaryRow(new PriceAggregatorService.AggregationResult(
                "CompletableFuture.allOf + exceptionally",
                cfFailureResult.quotes(),
                cfFailureResult.bestQuote(),
                cfFailureResult.elapsedMs()
        ));
        System.out.println("+---------------------------------------+-------------+------------------------+");
    }

    private static void printQuotes(PriceAggregatorService.AggregationResult result) {
        System.out.printf("%n[%s] Completed in %d ms%n", result.modeName(), result.elapsedMs());
        for (SupplierQuote quote : result.quotes()) {
            System.out.printf("  %-14s | Price: %8s | Latency: %4d ms | Status: %s%n",
                    quote.supplierName(),
                    quote.available() ? String.format("Rs.%.2f", quote.price()) : "N/A",
                    quote.latencyMs(),
                    quote.statusMessage());
        }
        result.bestQuote().ifPresentOrElse(
                best -> System.out.printf("  Best Quote -> %s at Rs.%.2f%n", best.supplierName(), best.price()),
                () -> System.out.println("  Best Quote -> None available")
        );
    }

    private static void printSummaryRow(PriceAggregatorService.AggregationResult result) {
        String bestText = result.bestQuote()
                .map(q -> String.format("%s (Rs.%.2f)", q.supplierName(), q.price()))
                .orElse("None");
        System.out.printf("| %-37s | %8d ms | %-22s |%n",
                result.modeName(), result.elapsedMs(), bestText);
    }
}
