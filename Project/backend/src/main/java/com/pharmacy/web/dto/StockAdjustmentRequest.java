package com.pharmacy.web.dto;

import jakarta.validation.constraints.NotBlank;

public class StockAdjustmentRequest {

    @NotBlank(message = "Batch number is required")
    private String batchNumber;

    @NotBlank(message = "Adjustment type is required")
    private String adjustmentType;

    private int quantityDelta;

    @NotBlank(message = "Reason is required")
    private String reason;

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public String getAdjustmentType() {
        return adjustmentType;
    }

    public void setAdjustmentType(String adjustmentType) {
        this.adjustmentType = adjustmentType;
    }

    public int getQuantityDelta() {
        return quantityDelta;
    }

    public void setQuantityDelta(int quantityDelta) {
        this.quantityDelta = quantityDelta;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
