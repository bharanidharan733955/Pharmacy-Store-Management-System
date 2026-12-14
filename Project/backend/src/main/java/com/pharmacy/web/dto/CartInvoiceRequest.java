package com.pharmacy.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class CartInvoiceRequest {

    public static class CartLineItem {
        @NotBlank(message = "Medicine ID is required")
        private String medicineId;

        @Min(value = 1, message = "Quantity must be at least 1")
        private int quantity;

        private String batchNumber;

        public CartLineItem() {
        }

        public CartLineItem(String medicineId, int quantity, String batchNumber) {
            this.medicineId = medicineId;
            this.quantity = quantity;
            this.batchNumber = batchNumber;
        }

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

        public String getBatchNumber() {
            return batchNumber;
        }

        public void setBatchNumber(String batchNumber) {
            this.batchNumber = batchNumber;
        }
    }

    @NotEmpty(message = "At least one item is required in the billing cart")
    @Valid
    private List<CartLineItem> items;

    private String prescriptionReference;

    private String paymentMethod = "CASH";

    public List<CartLineItem> getItems() {
        return items;
    }

    public void setItems(List<CartLineItem> items) {
        this.items = items;
    }

    public String getPrescriptionReference() {
        return prescriptionReference;
    }

    public void setPrescriptionReference(String prescriptionReference) {
        this.prescriptionReference = prescriptionReference;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
