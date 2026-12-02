package com.analytics.app;

import com.analytics.model.Order;
import com.analytics.service.OrderDatasetGenerator;
import com.analytics.service.SalesAnalyticsService;

import java.util.List;
import java.util.Map;
import java.util.NavigableMap;

public class SalesAnalyticsApp {

    public static void main(String[] args) {
        List<Order> orders = OrderDatasetGenerator.generateOrders(1_000, 20261202L);
        SalesAnalyticsService analytics = new SalesAnalyticsService();

        System.out.println("=== DAY 14: SALES ANALYTICS (1,000 ORDERS) ===");
        System.out.println("Total Orders Generated: " + orders.size());

        System.out.println("\n[1] Revenue by Category (groupingBy + summingDouble):");
        NavigableMap<String, Double> categoryRevenue = analytics.revenueByCategory(orders);
        categoryRevenue.forEach((cat, rev) -> System.out.printf("  %-16s : Rs.%,10.2f%n", cat, rev));

        System.out.println("\n[2] Top 3 Customers by Spend:");
        List<SalesAnalyticsService.CustomerSpend> top3 = analytics.topCustomers(orders, 3);
        for (int i = 0; i < top3.size(); i++) {
            var entry = top3.get(i);
            System.out.printf("  #%d %-18s : Rs.%,10.2f%n", i + 1, entry.customerName(), entry.totalSpend());
        }

        System.out.println("\n[3] Orders Partitioned by Status (Completed vs Non-Completed):");
        Map<Boolean, List<Order>> partitioned = analytics.partitionByCompletedStatus(orders);
        System.out.println("  Completed (true)     : " + partitioned.get(true).size() + " orders");
        System.out.println("  Pending/Cancelled    : " + partitioned.get(false).size() + " orders");

        System.out.println("\n[4] Average Basket Size:");
        System.out.printf("  Average Units/Order  : %.2f units%n", analytics.averageBasketSize(orders));

        System.out.println("\n[5] Comma-Joined Distinct Product List:");
        System.out.println("  " + analytics.commaJoinedProducts(orders));

        System.out.println("\n[6] Sequential vs Parallel CPU-Heavy Map Timing:");
        SalesAnalyticsService.ParallelBenchmarkResult timing = analytics.benchmarkSequentialVsParallel(orders);
        System.out.printf("  Sequential Stream    : %8.2f ms (checksum=%.4f)%n",
                timing.sequentialMs(), timing.sequentialChecksum());
        System.out.printf("  Parallel Stream      : %8.2f ms (checksum=%.4f)%n",
                timing.parallelMs(), timing.parallelChecksum());
        System.out.printf("  Parallel Speedup     : %.2fx (cores=%d)%n",
                timing.speedup(), Runtime.getRuntime().availableProcessors());
    }
}
