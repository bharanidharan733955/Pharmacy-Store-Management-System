package com.pharmacy.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class PartialRefundRequest {

    private String reason;
    private boolean restockReturned = true;

    @NotEmpty(message = "At least one return item must be specified.")
    private List<ReturnLine> items;

    public static class ReturnLine {
        private Long itemId;
        private String medicineId;
        private String batchNumber;

        @Min(value = 1, message = "Return quantity must be at least 1.")
        private int returnQuantity;

        public Long getItemId() {
            return itemId;
        }

        public void setItemId(Long itemId) {
            this.itemId = itemId;
        }

        public String getMedicineId() {
            return medicineId;
        }

        public void setMedicineId(String medicineId) {
            this.medicineId = medicineId;
        }

        public String getBatchNumber() {
            return batchNumber;
        }

        public void setBatchNumber(String batchNumber) {
            this.batchNumber = batchNumber;
        }

        public int getReturnQuantity() {
            return returnQuantity;
        }

        public void setReturnQuantity(int returnQuantity) {
            this.returnQuantity = returnQuantity;
        }
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public boolean isRestockReturned() {
        return restockReturned;
    }

    public void setRestockReturned(boolean restockReturned) {
        this.restockReturned = restockReturned;
    }

    public List<ReturnLine> getItems() {
        return items;
    }

    public void setItems(List<ReturnLine> items) {
        this.items = items;
    }
}
