package com.assignment10.solid.after.repository;

import com.assignment10.solid.after.model.Order;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryOrderRepository implements OrderRepository {
    private final Map<String, Double> storage = new HashMap<>();

    @Override
    public void save(Order order, double finalAmount) {
        storage.put(order.getId(), finalAmount);
    }

    @Override
    public Optional<Double> findFinalAmountById(String orderId) {
        return Optional.ofNullable(storage.get(orderId));
    }
}
