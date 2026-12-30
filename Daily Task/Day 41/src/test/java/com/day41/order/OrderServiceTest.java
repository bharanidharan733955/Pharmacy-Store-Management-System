package com.day41.order;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Mockito Tests - Stubs, Verify & ArgumentCaptor")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private NotificationSender notificationSender;

    @InjectMocks
    private OrderService orderService;

    @Captor
    private ArgumentCaptor<Order> orderCaptor;

    @Test
    @DisplayName("placeOrder saves entity with correct fields (ArgumentCaptor) and sends notification")
    void testPlaceOrderCapturesAndNotifies() {
        // Stub repository.save() to echo back the passed entity
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = orderService.placeOrder("buyer@example.com", "MED-101", 3, new BigDecimal("25.50"));

        // Capture saved Order entity
        verify(orderRepository, times(1)).save(orderCaptor.capture());
        Order savedOrder = orderCaptor.getValue();

        assertAll(
                () -> assertNotNull(savedOrder.getId()),
                () -> assertEquals("buyer@example.com", savedOrder.getCustomerEmail()),
                () -> assertEquals("MED-101", savedOrder.getSku()),
                () -> assertEquals(3, savedOrder.getQuantity()),
                () -> assertEquals(new BigDecimal("76.50"), savedOrder.getTotalAmount()),
                () -> assertEquals("PLACED", savedOrder.getStatus())
        );

        // Verify notification interaction
        verify(notificationSender, times(1)).sendConfirmation("buyer@example.com", result.getId());
        verifyNoMoreInteractions(orderRepository, notificationSender);
    }

    @Test
    @DisplayName("placeOrder rejects invalid quantity without saving or notifying")
    void testPlaceOrderInvalidQuantityNeverSavesOrNotifies() {
        assertThrows(IllegalArgumentException.class,
                () -> orderService.placeOrder("buyer@example.com", "MED-101", 0, new BigDecimal("10.00")));

        verify(orderRepository, never()).save(any(Order.class));
        verify(notificationSender, never()).sendConfirmation(anyString(), anyString());
    }

    @Test
    @DisplayName("cancelOrder stubs findById and captures CANCELLED status on save")
    void testCancelOrderCapturesCancelledStatus() {
        Order existing = new Order("ORD-001", "buyer@example.com", "MED-101", 2, new BigDecimal("50.00"), "PLACED");
        when(orderRepository.findById("ORD-001")).thenReturn(Optional.of(existing));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        orderService.cancelOrder("ORD-001");

        verify(orderRepository).findById("ORD-001");
        verify(orderRepository).save(orderCaptor.capture());
        assertEquals("CANCELLED", orderCaptor.getValue().getStatus());
        verifyNoInteractions(notificationSender);
    }

    @Test
    @DisplayName("cancelOrder throws when order is missing and never calls save")
    void testCancelOrderNotFound() {
        when(orderRepository.findById("MISSING")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> orderService.cancelOrder("MISSING"));

        verify(orderRepository).findById("MISSING");
        verify(orderRepository, never()).save(any(Order.class));
    }
}
