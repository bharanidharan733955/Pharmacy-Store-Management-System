package com.aggregator;

import com.aggregator.model.SupplierQuote;
import com.aggregator.service.PriceAggregatorService;
import com.aggregator.service.SupplierClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 16 - Price Aggregator Tests")
public class PriceAggregatorTest {

    private PriceAggregatorService service;
    private List<SupplierClient> healthySuppliers;

    @BeforeEach
    void setUp() {
        service = new PriceAggregatorService();
        healthySuppliers = List.of(
                new SupplierClient("Apex Pharma", 120L, 44.50),
                new SupplierClient("MedLife Dist", 160L, 41.20),
                new SupplierClient("CarePlus Hub", 200L, 46.80)
        );
    }

    @Nested
    @DisplayName("1. Sequential vs Concurrent Execution")
    class ConcurrencyModeTests {

        @Test
        @DisplayName("1a. Sequential fetches all 3 suppliers summing latency and picks lowest quote")
        void testSequentialFetch() {
            var res = service.fetchSequentially(healthySuppliers, "Amoxicillin 250mg");
            assertEquals(3, res.quotes().size());
            assertTrue(res.elapsedMs() >= 450L, "Sequential latency should approximate sum of delays");
            assertEquals("MedLife Dist", res.bestQuote().orElseThrow().supplierName());
            assertEquals(41.20, res.bestQuote().orElseThrow().price(), 0.001);
        }

        @Test
        @DisplayName("1b. ExecutorService + Callable runs concurrently faster than sequential")
        void testExecutorServiceFetch() {
            var seq = service.fetchSequentially(healthySuppliers, "Amoxicillin 250mg");
            var exec = service.fetchWithExecutorService(healthySuppliers, "Amoxicillin 250mg");

            assertEquals(3, exec.quotes().size());
            assertTrue(exec.elapsedMs() < seq.elapsedMs(),
                    "ExecutorService should run concurrently faster than sequential");
            assertEquals("MedLife Dist", exec.bestQuote().orElseThrow().supplierName());
        }

        @Test
        @DisplayName("1c. CompletableFuture.allOf runs concurrently and identifies lowest quote")
        void testCompletableFutureFetch() {
            var seq = service.fetchSequentially(healthySuppliers, "Amoxicillin 250mg");
            var cf = service.fetchWithCompletableFuture(healthySuppliers, "Amoxicillin 250mg");

            assertEquals(3, cf.quotes().size());
            assertTrue(cf.elapsedMs() < seq.elapsedMs(),
                    "CompletableFuture.allOf should run concurrently faster than sequential");
            assertEquals(41.20, cf.bestQuote().orElseThrow().price(), 0.001);
        }
    }

    @Nested
    @DisplayName("2. Fault Tolerance with exceptionally")
    class ExceptionallyTests {

        @Test
        @DisplayName("2a. One failing supplier recovers via exceptionally while remaining suppliers succeed")
        void testSingleSupplierFailureHandledGracefully() {
            List<SupplierClient> mixedSuppliers = List.of(
                    new SupplierClient("Apex Pharma", 100L, 44.50),
                    new SupplierClient("MedLife Dist", 120L, 41.20, true),
                    new SupplierClient("CarePlus Hub", 140L, 46.80)
            );

            var res = service.fetchWithCompletableFuture(mixedSuppliers, "Amoxicillin 250mg");
            assertEquals(3, res.quotes().size());

            SupplierQuote failedQuote = res.quotes().get(1);
            assertFalse(failedQuote.available());
            assertTrue(failedQuote.statusMessage().startsWith("FALLBACK"));

            assertTrue(res.bestQuote().isPresent());
            assertEquals("Apex Pharma", res.bestQuote().orElseThrow().supplierName());
            assertEquals(44.50, res.bestQuote().orElseThrow().price(), 0.001);
        }
    }
}
