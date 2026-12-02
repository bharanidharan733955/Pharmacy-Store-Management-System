package com.pharmacy.order.service;

import com.pharmacy.order.exception.InsufficientStockException;
import com.pharmacy.order.exception.InventorySyncException;
import com.pharmacy.order.model.Medicine;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InventoryService {
    private final Map<String, Medicine> inventory = new ConcurrentHashMap<>();
    private boolean simulateWarehouseSyncFailure = false;

    public void addMedicine(Medicine medicine) {
        inventory.put(medicine.getId(), medicine);
    }

    public Optional<Medicine> getMedicine(String medicineId) {
        return Optional.ofNullable(inventory.get(medicineId));
    }

    public void setSimulateWarehouseSyncFailure(boolean simulate) {
        this.simulateWarehouseSyncFailure = simulate;
    }

    public synchronized void checkAndReserveStock(String medicineId, int requestedQuantity)
            throws InsufficientStockException {

        if (simulateWarehouseSyncFailure || medicineId.startsWith("ERR_SYNC_")) {
            InventorySyncException syncCause = new InventorySyncException(
                    "Database connection timed out after 3000ms while locking SKU " + medicineId,
                    "WAREHOUSE_CLUSTER_NODE_04"
            );

            throw new InsufficientStockException(
                    medicineId,
                    inventory.containsKey(medicineId) ? inventory.get(medicineId).getName() : "Unknown SKU",
                    requestedQuantity,
                    0,
                    "Failed to reserve stock for SKU [" + medicineId + "] due to warehouse sync failure",
                    syncCause
            );
        }

        Medicine medicine = inventory.get(medicineId);
        if (medicine == null) {
            throw new InsufficientStockException(
                    medicineId,
                    "Non-Existent Medicine",
                    requestedQuantity,
                    0
            );
        }

        int currentStock = medicine.getStockQuantity();
        if (requestedQuantity > currentStock) {
            throw new InsufficientStockException(
                    medicine.getId(),
                    medicine.getName(),
                    requestedQuantity,
                    currentStock
            );
        }

        medicine.reduceStock(requestedQuantity);
    }

    public synchronized void releaseStock(String medicineId, int quantity) {
        Medicine medicine = inventory.get(medicineId);
        if (medicine != null) {
            medicine.addStock(quantity);
        }
    }
}
