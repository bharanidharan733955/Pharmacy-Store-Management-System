package com.pharmacy.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class CreatePurchaseRequestDTO {

    @NotBlank(message = "Medicine ID is required")
    private String medicineId;

    @Min(value = 1, message = "Requested quantity must be at least 1")
    private int quantity;

    private String reason;

    public CreatePurchaseRequestDTO() {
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

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
