package com.shapeinvoice.app;

import com.shapeinvoice.model.Circle;
import com.shapeinvoice.model.InvoiceLine;
import com.shapeinvoice.model.Rectangle;
import com.shapeinvoice.model.Shape;
import com.shapeinvoice.model.Triangle;
import com.shapeinvoice.service.InputSanitizer;
import com.shapeinvoice.service.InvoiceEmailRenderer;
import com.shapeinvoice.service.ShapeAreaCalculator;

import java.util.ArrayList;
import java.util.List;

public class ShapeAndInvoiceApp {

    public static void main(String[] args) {
        System.out.println("=== DAY 17: SHAPE & INVOICE LAB ===");

        System.out.println("\n[1] Sealed Shape Pattern-Matching Switch:");
        List<Shape> shapes = List.of(
                new Circle(5.0),
                new Rectangle(4.0, 6.5),
                new Triangle(8.0, 3.5)
        );
        shapes.stream()
                .map(ShapeAreaCalculator::describe)
                .forEach(System.out::println);

        System.out.println("\n[2] Cleaning User Input with strip() & isBlank():");
        String rawName = "\u2003  Aarav Sharma \t\n ";
        String rawEmail = "  AARAV.SHARMA@EXAMPLE.COM\u2003";
        String blankNote = "\u2003   \t";
        System.out.println("  Cleaned Name : '" + InputSanitizer.cleanRequired(rawName, "Name") + "'");
        System.out.println("  Cleaned Email: '" + InputSanitizer.normalizeEmail(rawEmail) + "'");
        System.out.println("  Blank Fallback: '" + InputSanitizer.cleanOptional(blankNote, "No notes") + "'");
        try {
            InputSanitizer.cleanRequired(" \u2003\n ", "Customer Name");
        } catch (IllegalArgumentException ex) {
            System.out.println("  Rejected Blank: " + ex.getMessage());
        }

        System.out.println("\n[3] UnsupportedOperationException on List.of:");
        List<InvoiceLine> immutableLines = List.of(
                new InvoiceLine("  Paracetamol 500mg ", 2, 15.50),
                new InvoiceLine("Amoxicillin 250mg", 1, 45.00)
        );
        try {
            immutableLines.add(new InvoiceLine("Cetirizine 10mg", 1, 12.00));
        } catch (UnsupportedOperationException ex) {
            System.out.println("  Caught UnsupportedOperationException on List.of().add(): unmodifiable list");
        }
        List<InvoiceLine> mutableCopy = new ArrayList<>(immutableLines);
        mutableCopy.add(new InvoiceLine("Cetirizine 10mg", 1, 12.00));
        System.out.println("  Mutable copy size after add: " + mutableCopy.size());

        System.out.println("\n[4] Invoice Email Template (Text Block):");
        InvoiceEmailRenderer renderer = new InvoiceEmailRenderer();
        String emailBody = renderer.renderEmail(" INV-2026-409 ", rawName, rawEmail, immutableLines);
        System.out.println(emailBody);
    }
}
