package com.analytics.service;

import com.analytics.model.Order;
import com.analytics.model.OrderLine;
import com.analytics.model.OrderStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class OrderDatasetGenerator {

    private record CatalogSeed(String productName, String category, double unitPrice) {
    }

    private static final List<CatalogSeed> CATALOG = List.of(
            new CatalogSeed("Paracetamol 500mg", "Analgesic", 15.50),
            new CatalogSeed("Ibuprofen 400mg", "Analgesic", 28.00),
            new CatalogSeed("Amoxicillin 250mg", "Antibiotic", 45.00),
            new CatalogSeed("Azithromycin 500mg", "Antibiotic", 89.50),
            new CatalogSeed("Cetirizine 10mg", "Antihistamine", 12.00),
            new CatalogSeed("Atorvastatin 20mg", "Cardiology", 68.75),
            new CatalogSeed("Metformin 500mg", "Endocrinology", 34.00),
            new CatalogSeed("Omeprazole 20mg", "Gastro", 28.40),
            new CatalogSeed("Vitamin D3 60K", "Supplement", 115.00),
            new CatalogSeed("Zinc Sulphate 20mg", "Supplement", 22.00)
    );

    private static final List<String> CUSTOMERS = List.of(
            "Aarav Sharma", "Diya Nair", "Rohan Verma", "Sneha Iyer", "Kabir Mehta",
            "Ananya Gupta", "Vikram Rao", "Priya Menon", "Arjun Patel", "Meera Krishnan",
            "Siddharth Joshi", "Neha Kulkarni", "Kiran Deshmukh", "Pooja Reddy", "Varun Kapoor"
    );

    private OrderDatasetGenerator() {
    }

    public static List<Order> generateOrders(int count, long seed) {
        if (count <= 0) {
            throw new IllegalArgumentException("Order count must be positive.");
        }
        Random random = new Random(seed);
        List<Order> orders = new ArrayList<>(count);

        for (int i = 1; i <= count; i++) {
            String orderId = String.format("ORD-%04d", i);
            String customer = CUSTOMERS.get(random.nextInt(CUSTOMERS.size()));
            int statusRoll = random.nextInt(100);
            OrderStatus status = statusRoll < 78
                    ? OrderStatus.COMPLETED
                    : (statusRoll < 90 ? OrderStatus.PENDING : OrderStatus.CANCELLED);

            int lineCount = 1 + random.nextInt(4);
            List<OrderLine> lines = new ArrayList<>(lineCount);
            for (int j = 0; j < lineCount; j++) {
                CatalogSeed item = CATALOG.get(random.nextInt(CATALOG.size()));
                int qty = 1 + random.nextInt(5);
                lines.add(new OrderLine(item.productName(), item.category(), qty, item.unitPrice()));
            }
            orders.add(new Order(orderId, customer, status, lines));
        }

        return List.copyOf(orders);
    }
}
