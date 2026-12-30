package com.assignment10.solid.after.service;

import com.assignment10.solid.after.model.Order;
import com.assignment10.solid.after.notification.EmailNotifier;
import com.assignment10.solid.after.repository.OrderRepository;
import com.assignment10.solid.after.strategy.DiscountStrategy;
import com.assignment10.solid.after.validator.OrderValidator;

/**
 * Refactored OrderService following SRP and Dependency Inversion Principle (DIP):
 *   - Delegates validation to OrderValidator
 *   - Delegates pricing/discount to DiscountStrategy abstraction
 *   - Delegates persistence to OrderRepository abstraction
 *   - Delegates email sending to EmailNotifier abstraction
 * All dependencies are provided via Constructor Injection.
 */
public class OrderService {

    private final OrderValidator validator;
    private final OrderRepository orderRepository;
    private final EmailNotifier emailNotifier;
    private final DiscountStrategy discountStrategy;

    public OrderService(
            OrderValidator validator,
            OrderRepository orderRepository,
            EmailNotifier emailNotifier,
            DiscountStrategy discountStrategy) {
        this.validator = validator;
        this.orderRepository = orderRepository;
        this.emailNotifier = emailNotifier;
        this.discountStrategy = discountStrategy;
    }

    public double processOrder(Order order) {
        validator.validate(order);
        double finalAmount = discountStrategy.applyDiscount(order.getAmount());
        orderRepository.save(order, finalAmount);
        emailNotifier.sendOrderConfirmation(order.getCustomerEmail(), order.getId(), finalAmount);
        return finalAmount;
    }
}
