package com.assignment10.solid.after.repository;

import com.assignment10.solid.after.model.Order;

import java.util.Optional;

/**
 * Repository Pattern abstraction: hides storage details from business logic.
 */
public interface OrderRepository {
    void save(Order order, double finalAmount);
    Optional<Double> findFinalAmountById(String orderId);
}
