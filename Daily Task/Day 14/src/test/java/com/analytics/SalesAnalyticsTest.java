package com.analytics;

import com.analytics.model.Order;
import com.analytics.model.OrderLine;
import com.analytics.model.OrderStatus;
import com.analytics.service.OrderDatasetGenerator;
import com.analytics.service.SalesAnalyticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.NavigableMap;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 14 - Sales Analytics Tests")
public class SalesAnalyticsTest {

    private SalesAnalyticsService analytics;
    private List<Order> sampleOrders;
    private List<Order> thousandOrders;

    @BeforeEach
    void setUp() {
        analytics = new SalesAnalyticsService();
        sampleOrders = List.of(
                new Order("O1", "Alice", OrderStatus.COMPLETED, List.of(
                        new OrderLine("Paracetamol", "Analgesic", 2, 15.0),
                        new OrderLine("Amoxicillin", "Antibiotic", 1, 50.0)
                )),
                new Order("O2", "Bob", OrderStatus.PENDING, List.of(
                        new OrderLine("Vitamin D3", "Supplement", 3, 100.0)
                )),
                new Order("O3", "Alice", OrderStatus.COMPLETED, List.of(
                        new OrderLine("Paracetamol", "Analgesic", 4, 15.0)
                )),
                new Order("O4", "Charlie", OrderStatus.CANCELLED, List.of(
                        new OrderLine("Cetirizine", "Antihistamine", 2, 10.0)
                )),
                new Order("O5", "Diana", OrderStatus.COMPLETED, List.of(
                        new OrderLine("Vitamin D3", "Supplement", 1, 100.0)
                ))
        );
        thousandOrders = OrderDatasetGenerator.generateOrders(1_000, 20261202L);
    }

    @Nested
    @DisplayName("1. Stream Aggregations & Collectors")
    class AggregationTests {

        @Test
        @DisplayName("1a. Revenue by category uses groupingBy + summingDouble accurately")
        void testRevenueByCategory() {
            NavigableMap<String, Double> byCat = analytics.revenueByCategory(sampleOrders);
            assertEquals(90.0, byCat.get("Analgesic"), 0.001);
            assertEquals(50.0, byCat.get("Antibiotic"), 0.001);
            assertEquals(20.0, byCat.get("Antihistamine"), 0.001);
            assertEquals(400.0, byCat.get("Supplement"), 0.001);
        }

        @Test
        @DisplayName("1b. Top 3 customers ranked descending by cumulative spend")
        void testTop3Customers() {
            List<SalesAnalyticsService.CustomerSpend> top3 = analytics.topCustomers(sampleOrders, 3);
            assertEquals(3, top3.size());
            assertEquals("Bob", top3.get(0).customerName());
            assertEquals(300.0, top3.get(0).totalSpend(), 0.001);
            assertEquals("Alice", top3.get(1).customerName());
            assertEquals(140.0, top3.get(1).totalSpend(), 0.001);
            assertEquals("Diana", top3.get(2).customerName());
            assertEquals(100.0, top3.get(2).totalSpend(), 0.001);
        }

        @Test
        @DisplayName("1c. Orders partitioned into completed vs non-completed")
        void testPartitionByStatus() {
            Map<Boolean, List<Order>> partitioned = analytics.partitionByCompletedStatus(sampleOrders);
            assertEquals(3, partitioned.get(true).size());
            assertEquals(2, partitioned.get(false).size());
        }

        @Test
        @DisplayName("1d. Average basket size and comma-joined product list")
        void testBasketAndJoinedProducts() {
            assertEquals(2.6, analytics.averageBasketSize(sampleOrders), 0.001);
            assertEquals("Amoxicillin, Cetirizine, Paracetamol, Vitamin D3",
                    analytics.commaJoinedProducts(sampleOrders));
        }
    }

    @Nested
    @DisplayName("2. 1,000-Order Dataset & Sequential vs Parallel Benchmark")
    class ScaleAndParallelTests {

        @Test
        @DisplayName("2a. Generates 1,000 orders and computes consistent category revenue")
        void testThousandOrderMetrics() {
            assertEquals(1_000, thousandOrders.size());
            assertFalse(analytics.revenueByCategory(thousandOrders).isEmpty());
            assertEquals(3, analytics.topCustomers(thousandOrders, 3).size());
            Map<Boolean, List<Order>> part = analytics.partitionByCompletedStatus(thousandOrders);
            assertEquals(1_000, part.get(true).size() + part.get(false).size());
        }

        @Test
        @DisplayName("2b. Sequential and parallel CPU-heavy streams yield matching checksums")
        void testSequentialVsParallelChecksum() {
            SalesAnalyticsService.ParallelBenchmarkResult timing =
                    analytics.benchmarkSequentialVsParallel(thousandOrders);

            assertEquals(timing.sequentialChecksum(), timing.parallelChecksum(), 1e-6);
            assertTrue(timing.sequentialMs() > 0.0);
            assertTrue(timing.parallelMs() > 0.0);
        }
    }
}
