package com.assignment10.solid;

import com.assignment10.solid.after.model.Order;
import com.assignment10.solid.after.notification.ConsoleEmailNotifier;
import com.assignment10.solid.after.repository.InMemoryOrderRepository;
import com.assignment10.solid.after.service.OrderService;
import com.assignment10.solid.after.strategy.FlatDiscountStrategy;
import com.assignment10.solid.after.strategy.NoDiscountStrategy;
import com.assignment10.solid.after.strategy.PercentageDiscountStrategy;
import com.assignment10.solid.after.validator.OrderValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SolidAndPatternsTest {

    @Test
    @DisplayName("SRP + Constructor DI + NoDiscountStrategy processes valid order")
    void testNoDiscountStrategy() {
        InMemoryOrderRepository repo = new InMemoryOrderRepository();
        ConsoleEmailNotifier notifier = new ConsoleEmailNotifier();
        OrderService service = new OrderService(new OrderValidator(), repo, notifier, new NoDiscountStrategy());

        Order order = Order.builder()
                .id("ORD-101")
                .customerEmail("buyer@example.com")
                .amount(500.0)
                .build();

        double total = service.processOrder(order);

        assertEquals(500.0, total, 0.001);
        assertEquals(500.0, repo.findFinalAmountById("ORD-101").orElseThrow(), 0.001);
        assertEquals(1, notifier.getSentMessages().size());
    }

    @Test
    @DisplayName("Strategy swap: PercentageDiscountStrategy applies 10% off")
    void testPercentageDiscountStrategy() {
        InMemoryOrderRepository repo = new InMemoryOrderRepository();
        ConsoleEmailNotifier notifier = new ConsoleEmailNotifier();
        OrderService service = new OrderService(new OrderValidator(), repo, notifier, new PercentageDiscountStrategy(10));

        Order order = Order.builder()
                .id("ORD-102")
                .customerEmail("vip@example.com")
                .amount(500.0)
                .build();

        double total = service.processOrder(order);

        assertEquals(450.0, total, 0.001);
        assertEquals(450.0, repo.findFinalAmountById("ORD-102").orElseThrow(), 0.001);
    }

    @Test
    @DisplayName("Strategy swap: FlatDiscountStrategy subtracts flat amount and floors at zero")
    void testFlatDiscountStrategy() {
        InMemoryOrderRepository repo = new InMemoryOrderRepository();
        ConsoleEmailNotifier notifier = new ConsoleEmailNotifier();
        OrderService service = new OrderService(new OrderValidator(), repo, notifier, new FlatDiscountStrategy(120));

        Order order = Order.builder()
                .id("ORD-103")
                .customerEmail("member@example.com")
                .amount(100.0)
                .build();

        double total = service.processOrder(order);

        assertEquals(0.0, total, 0.001);
    }

    @Test
    @DisplayName("SRP: Validation failure prevents repository save and email notification")
    void testValidationStopsSaveAndEmail() {
        InMemoryOrderRepository repo = new InMemoryOrderRepository();
        ConsoleEmailNotifier notifier = new ConsoleEmailNotifier();
        OrderService service = new OrderService(new OrderValidator(), repo, notifier, new NoDiscountStrategy());

        Order invalidOrder = Order.builder()
                .id("ORD-BAD")
                .customerEmail("invalid-email")
                .amount(-10.0)
                .build();

        assertThrows(IllegalArgumentException.class, () -> service.processOrder(invalidOrder));
        assertTrue(repo.findFinalAmountById("ORD-BAD").isEmpty());
        assertTrue(notifier.getSentMessages().isEmpty());
    }
}
