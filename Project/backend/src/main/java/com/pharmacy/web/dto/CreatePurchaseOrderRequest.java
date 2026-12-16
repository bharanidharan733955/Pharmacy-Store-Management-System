package com.pharmacy.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class CreatePurchaseOrderRequest {

    @NotBlank(message = "Supplier ID is required")
    private String supplierId;

    private String requestId;

    @NotEmpty(message = "At least one medicine item is required")
    @Valid
    private List<OrderLineItem> items;

    public static class OrderLineItem {
        @NotBlank(message = "Medicine ID is required")
        private String medicineId;

        @Min(value = 1, message = "Ordered quantity must be at least 1")
        private int quantity;

        private Double unitCost;

        private Double profitPercentage;

        public String getMedicineId() {
            return medicineId;
        }

        public void setMedicineId(String medicineId) {
            this.medicineId = medicineId;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public Double getUnitCost() {
            return unitCost;
        }

        public void setUnitCost(Double unitCost) {
            this.unitCost = unitCost;
        }

        public Double getProfitPercentage() {
            return profitPercentage;
        }

        public void setProfitPercentage(Double profitPercentage) {
            this.profitPercentage = profitPercentage;
        }
    }

    public String getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public List<OrderLineItem> getItems() {
        return items;
    }

    public void setItems(List<OrderLineItem> items) {
        this.items = items;
    }
}
