package com.pharmacy.order.exception;

public class InventorySyncException extends Exception {
    private final String warehouseNode;

    public InventorySyncException(String message, String warehouseNode) {
        super(message);
        this.warehouseNode = warehouseNode;
    }

    public InventorySyncException(String message, String warehouseNode, Throwable cause) {
        super(message, cause);
        this.warehouseNode = warehouseNode;
    }

    public String getWarehouseNode() {
        return warehouseNode;
    }
}
