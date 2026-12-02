package com.pharmacy.practical.model;

import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/**
 * Customer POS Invoice aggregating billed items, discount policy, prescription reference, and totals.
 */
public class Invoice extends BaseEntity {

    private static int counter = 0;

    private final String customerName;
    private final String prescriptionReference;
    private final String discountAppliedName;
    private final double subtotal;
    private final double discountAmount;
    private final double netPayable;
    private final List<InvoiceLineItem> lineItems;

    public Invoice(String customerName, String prescriptionReference, String discountAppliedName,
                   double subtotal, double discountAmount, List<InvoiceLineItem> lineItems) {
        super(nextId());
        this.customerName = (customerName == null || customerName.trim().isEmpty())
                ? "Walk-In Customer" : customerName.trim();
        this.prescriptionReference = (prescriptionReference == null || prescriptionReference.trim().isEmpty())
                ? "N/A (OTC)" : prescriptionReference.trim();
        this.discountAppliedName = discountAppliedName;
        this.subtotal = subtotal;
        this.discountAmount = discountAmount;
        this.netPayable = Math.max(0.0, subtotal - discountAmount);
        this.lineItems = List.copyOf(lineItems);
    }

    private static String nextId() {
        counter++;
        return String.format("INV-%04d", counter);
    }

    public static void resetCounter() {
        counter = 0;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getPrescriptionReference() {
        return prescriptionReference;
    }

    public String getDiscountAppliedName() {
        return discountAppliedName;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getNetPayable() {
        return netPayable;
    }

    public List<InvoiceLineItem> getLineItems() {
        return Collections.unmodifiableList(lineItems);
    }

    public String formatDetailedReceipt() {
        StringBuilder sb = new StringBuilder();
        String ts = getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        sb.append("====================================================================================\n");
        sb.append(String.format("  PHARMACY POS INVOICE: %-10s | Date: %s%n", getId(), ts));
        sb.append(String.format("  Customer: %-24s | Rx Ref: %s%n", customerName, prescriptionReference));
        sb.append("------------------------------------------------------------------------------------\n");
        for (InvoiceLineItem item : lineItems) {
            sb.append("  ").append(item).append("\n");
        }
        sb.append("------------------------------------------------------------------------------------\n");
        sb.append(String.format("  Subtotal : Rs.%9.2f%n", subtotal));
        sb.append(String.format("  Discount : -Rs.%8.2f (%s)%n", discountAmount, discountAppliedName));
        sb.append(String.format("  NET TOTAL: Rs.%9.2f%n", netPayable));
        sb.append("====================================================================================");
        return sb.toString();
    }

    @Override
    public String toString() {
        String ts = getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return String.format("[%s] %s | Customer: %-18s | Items: %d | Net: Rs.%8.2f | Rx: %s",
                ts, getId(), customerName, lineItems.size(), netPayable, prescriptionReference);
    }
}

