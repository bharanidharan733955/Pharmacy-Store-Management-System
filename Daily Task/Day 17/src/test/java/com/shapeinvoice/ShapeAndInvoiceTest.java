package com.shapeinvoice;

import com.shapeinvoice.model.Circle;
import com.shapeinvoice.model.InvoiceLine;
import com.shapeinvoice.model.Rectangle;
import com.shapeinvoice.model.Shape;
import com.shapeinvoice.model.Triangle;
import com.shapeinvoice.service.InputSanitizer;
import com.shapeinvoice.service.InvoiceEmailRenderer;
import com.shapeinvoice.service.ShapeAreaCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 17 - Shape & Invoice Lab Tests")
public class ShapeAndInvoiceTest {

    @Nested
    @DisplayName("1. Sealed Shape & Pattern-Matching Switch Tests")
    class ShapeTests {

        @Test
        @DisplayName("1a. Calculates exact areas for Circle, Rectangle, and Triangle records")
        void testAreaCalculations() {
            Shape circle = new Circle(3.0);
            Shape rect = new Rectangle(4.0, 5.5);
            Shape tri = new Triangle(6.0, 4.0);

            assertEquals(Math.PI * 9.0, ShapeAreaCalculator.calculateArea(circle), 0.0001);
            assertEquals(22.0, ShapeAreaCalculator.calculateArea(rect), 0.0001);
            assertEquals(12.0, ShapeAreaCalculator.calculateArea(tri), 0.0001);
        }

        @Test
        @DisplayName("1b. Rejects non-positive dimensions and null shape")
        void testValidation() {
            assertThrows(IllegalArgumentException.class, () -> new Circle(0.0));
            assertThrows(IllegalArgumentException.class, () -> new Rectangle(-2.0, 4.0));
            assertThrows(IllegalArgumentException.class, () -> new Triangle(3.0, -1.0));
            assertThrows(IllegalArgumentException.class, () -> ShapeAreaCalculator.calculateArea(null));
        }
    }

    @Nested
    @DisplayName("2. Text Block Invoice Email & List.of Immutability Tests")
    class InvoiceAndListTests {

        @Test
        @DisplayName("2a. Renders formatted invoice email text block with cleaned customer fields")
        void testInvoiceEmailRendering() {
            InvoiceEmailRenderer renderer = new InvoiceEmailRenderer();
            List<InvoiceLine> lines = List.of(
                    new InvoiceLine("Paracetamol 500mg", 2, 15.00),
                    new InvoiceLine("Vitamin D3", 1, 100.00)
            );
            String email = renderer.renderEmail(" INV-900 ", "  Diya Nair\u2003", " DIYA@STORE.IN ", lines);

            assertTrue(email.contains("To: Diya Nair <diya@store.in>"));
            assertTrue(email.contains("Subject: Invoice INV-900 - Pharmacy Store Order Confirmation"));
            assertTrue(email.contains("Subtotal   : Rs.130.00"));
            assertTrue(email.contains("GST (12%)  : Rs.15.60"));
            assertTrue(email.contains("Total Paid : Rs.145.60"));
        }

        @Test
        @DisplayName("2b. List.of throws UnsupportedOperationException on mutating operations")
        void testListOfUnsupportedOperations() {
            List<String> items = List.of("A", "B", "C");
            assertThrows(UnsupportedOperationException.class, () -> items.add("D"));
            assertThrows(UnsupportedOperationException.class, () -> items.remove(0));
            assertThrows(UnsupportedOperationException.class, () -> items.set(1, "Z"));
            assertThrows(UnsupportedOperationException.class, items::clear);
        }
    }

    @Nested
    @DisplayName("3. Input Sanitizer (strip & isBlank) Tests")
    class SanitizerTests {

        @Test
        @DisplayName("3a. strip() removes Unicode whitespace and isBlank() rejects whitespace-only strings")
        void testStripAndIsBlank() {
            assertEquals("Rohan", InputSanitizer.cleanRequired("\u2003\t Rohan \n", "Name"));
            assertEquals("Default", InputSanitizer.cleanOptional(" \u2003 ", "Default"));
            assertEquals("user@domain.com", InputSanitizer.normalizeEmail("  USER@DOMAIN.COM\u2003"));

            assertThrows(IllegalArgumentException.class,
                    () -> InputSanitizer.cleanRequired("\u2003 \t \n", "Name"));
            assertThrows(IllegalArgumentException.class,
                    () -> InputSanitizer.cleanRequired(null, "Name"));
        }
    }
}
