package com.pharmacy.order.service;

import com.pharmacy.order.exception.InsufficientStockException;
import com.pharmacy.order.exception.InvalidQuantityException;
import com.pharmacy.order.exception.OrderProcessingException;
import com.pharmacy.order.model.Order;
import com.pharmacy.order.model.OrderItem;
import com.pharmacy.order.model.OrderStatus;

import java.util.ArrayList;
import java.util.List;

public class OrderProcessor {
    private final InventoryService inventoryService;
    private final AuditService auditService;

    public OrderProcessor(InventoryService inventoryService, AuditService auditService) {
        this.inventoryService = inventoryService;
        this.auditService = auditService;
    }

    public void validateOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        for (OrderItem item : order.getItems()) {

            if (item.getQuantity() <= 0) {
                throw new InvalidQuantityException(
                        item.getMedicineId(),
                        item.getQuantity(),
                        "Quantity must be strictly positive (greater than 0)"
                );
            }
            if (item.getQuantity() > 1000) {
                throw new InvalidQuantityException(
                        item.getMedicineId(),
                        item.getQuantity(),
                        "Quantity exceeds statutory prescription limit of 1000 units per order"
                );
            }
        }
    }

    public Order processOrder(Order order)
            throws InsufficientStockException, InvalidQuantityException, OrderProcessingException {

        OrderStatus finalStatus = OrderStatus.FAILED;
        Throwable capturedException = null;
        List<OrderItem> reservedItems = new ArrayList<>();

        try {
            order.setStatus(OrderStatus.PROCESSING);

            validateOrder(order);

            for (OrderItem item : order.getItems()) {
                inventoryService.checkAndReserveStock(item.getMedicineId(), item.getQuantity());
                reservedItems.add(item);
            }

            finalStatus = OrderStatus.CONFIRMED;
            order.setStatus(finalStatus);
            return order;

        } catch (InsufficientStockException | InvalidQuantityException ex) {

            capturedException = ex;
            finalStatus = (ex instanceof InvalidQuantityException) ? OrderStatus.REJECTED : OrderStatus.FAILED;
            order.setStatus(finalStatus);

            rollbackReservedStock(reservedItems);

            throw ex;

        } catch (Exception ex) {

            capturedException = ex;
            finalStatus = OrderStatus.FAILED;
            order.setStatus(finalStatus);

            rollbackReservedStock(reservedItems);

            throw new OrderProcessingException(
                    order.getOrderId(),
                    "Unexpected system error during order processing pipeline",
                    ex
            );

        } finally {

            auditService.recordAudit(
                    order.getOrderId(),
                    "PROCESS_ORDER",
                    finalStatus,
                    capturedException == null
                            ? "Order processed and confirmed successfully"
                            : capturedException.getMessage(),
                    capturedException
            );
        }
    }

    private void rollbackReservedStock(List<OrderItem> reservedItems) {
        for (OrderItem item : reservedItems) {
            try {
                inventoryService.releaseStock(item.getMedicineId(), item.getQuantity());
            } catch (Exception e) {

            }
        }
    }

    public InventoryService getInventoryService() {
        return inventoryService;
    }

    public AuditService getAuditService() {
        return auditService;
    }
}
