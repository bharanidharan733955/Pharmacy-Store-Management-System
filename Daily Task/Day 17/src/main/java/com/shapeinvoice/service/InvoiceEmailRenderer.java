package com.shapeinvoice.service;

import com.shapeinvoice.model.InvoiceLine;

import java.util.List;

public class InvoiceEmailRenderer {

    public String renderEmail(String invoiceId,
                              String rawCustomerName,
                              String rawCustomerEmail,
                              List<InvoiceLine> lines) {
        String cleanInvoiceId = InputSanitizer.cleanRequired(invoiceId, "Invoice ID");
        String cleanName = InputSanitizer.cleanRequired(rawCustomerName, "Customer name");
        String cleanEmail = InputSanitizer.normalizeEmail(rawCustomerEmail);

        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Invoice must contain at least one line item.");
        }

        double subtotal = lines.stream()
                .mapToDouble(InvoiceLine::lineTotal)
                .sum();
        double gst = Math.round(subtotal * 0.12 * 100.0) / 100.0;
        double grandTotal = subtotal + gst;

        StringBuilder itemsBlock = new StringBuilder();
        for (InvoiceLine line : lines) {
            itemsBlock.append(String.format("  - %-22s x%-3d  Rs.%8.2f%n",
                    line.itemName(), line.quantity(), line.lineTotal()));
        }

        return """
                To: %s <%s>
                Subject: Invoice %s - Pharmacy Store Order Confirmation

                Dear %s,

                Thank you for shopping with Pharmacy Store. Here is your invoice summary:

                Items Purchased:
                %s
                Subtotal   : Rs.%.2f
                GST (12%%)  : Rs.%.2f
                Total Paid : Rs.%.2f

                Regards,
                Pharmacy Billing Desk
                """.formatted(
                cleanName,
                cleanEmail,
                cleanInvoiceId,
                cleanName,
                itemsBlock.toString(),
                subtotal,
                gst,
                grandTotal
        );
    }
}
