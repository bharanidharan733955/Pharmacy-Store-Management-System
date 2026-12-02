package com.analytics.service;

import com.analytics.model.Order;
import com.analytics.model.OrderLine;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class SalesAnalyticsService {

    public record CustomerSpend(String customerName, double totalSpend) {
    }

    public record ParallelBenchmarkResult(double sequentialMs, double parallelMs, double speedup,
                                          double sequentialChecksum, double parallelChecksum) {
    }

    public NavigableMap<String, Double> revenueByCategory(List<Order> orders) {
        return orders.stream()
                .flatMap(order -> order.items().stream())
                .collect(Collectors.groupingBy(
                        OrderLine::category,
                        TreeMap::new,
                        Collectors.summingDouble(OrderLine::lineRevenue)
                ));
    }

    public List<CustomerSpend> topCustomers(List<Order> orders, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        Map<String, Double> spendByCustomer = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::customerName,
                        Collectors.summingDouble(Order::totalRevenue)
                ));

        return spendByCustomer.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(limit)
                .map(entry -> new CustomerSpend(entry.getKey(), entry.getValue()))
                .toList();
    }

    public Map<Boolean, List<Order>> partitionByCompletedStatus(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.partitioningBy(Order::isCompleted));
    }

    public double averageBasketSize(List<Order> orders) {
        return orders.stream()
                .mapToInt(Order::totalUnits)
                .average()
                .orElse(0.0);
    }

    public String commaJoinedProducts(List<Order> orders) {
        return orders.stream()
                .flatMap(order -> order.items().stream())
                .map(OrderLine::productName)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));
    }

    public ParallelBenchmarkResult benchmarkSequentialVsParallel(List<Order> orders) {
        List<Order> warmupSlice = orders.subList(0, Math.min(100, orders.size()));
        warmupSlice.stream().mapToDouble(SalesAnalyticsService::cpuHeavyScore).sum();
        warmupSlice.parallelStream().mapToDouble(SalesAnalyticsService::cpuHeavyScore).sum();

        long t1 = System.nanoTime();
        double seqSum = orders.stream()
                .mapToDouble(SalesAnalyticsService::cpuHeavyScore)
                .sum();
        long t2 = System.nanoTime();

        long t3 = System.nanoTime();
        double parSum = orders.parallelStream()
                .mapToDouble(SalesAnalyticsService::cpuHeavyScore)
                .sum();
        long t4 = System.nanoTime();

        double seqMs = (t2 - t1) / 1_000_000.0;
        double parMs = Math.max(0.001, (t4 - t3) / 1_000_000.0);
        return new ParallelBenchmarkResult(seqMs, parMs, seqMs / parMs, seqSum, parSum);
    }

    public static double cpuHeavyScore(Order order) {
        double acc = order.totalRevenue();
        int rounds = 15_000;
        for (int i = 1; i <= rounds; i++) {
            acc = Math.sin(acc + i * 0.0001) + Math.sqrt(Math.abs(acc) + 1.0);
        }
        return acc;
    }
}
