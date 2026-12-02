package com.toolkit.io;

import com.toolkit.model.Product;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads Product records from products.csv using try-with-resources for deterministic stream closure.
 */
public class ProductCsvReader {

    public List<Product> readProducts(Path csvPath) throws IOException {
        if (csvPath == null) {
            throw new IllegalArgumentException("CSV path must not be null.");
        }

        List<Product> products = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (lineNumber == 1 && trimmed.toLowerCase().startsWith("id,")) {
                    continue;
                }
                products.add(parseRow(trimmed, lineNumber));
            }
        }
        return List.copyOf(products);
    }

    private Product parseRow(String row, int lineNumber) {
        String[] parts = row.split(",");
        if (parts.length != 5) {
            throw new IllegalArgumentException(
                    String.format("Malformed CSV row at line %d: expected 5 columns, found %d (%s)",
                            lineNumber, parts.length, row));
        }
        try {
            String id = parts[0].trim();
            String name = parts[1].trim();
            String category = parts[2].trim();
            double price = Double.parseDouble(parts[3].trim());
            int stock = Integer.parseInt(parts[4].trim());
            return new Product(id, name, category, price, stock);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    String.format("Invalid numeric field at line %d: %s", lineNumber, row), ex);
        }
    }
}
