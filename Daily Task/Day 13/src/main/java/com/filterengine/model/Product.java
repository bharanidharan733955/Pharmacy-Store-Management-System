package com.filterengine.model;

import java.util.Objects;

public class Product {

    private final String id;
    private final String name;
    private final String category;
    private final double price;
    private final int stock;

    public Product() {
        this("P000", "Generic Item", "General", 10.0, 1);
    }

    public Product(String id, String name, String category, double price, int stock) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Product ID must not be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank.");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Product category must not be blank.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Product price cannot be negative.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Product stock cannot be negative.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.category = category.trim();
        this.price = price;
        this.stock = stock;
    }

    public static Product createDefault() {
        return new Product("P-DEF", "Standard Saline 100ml", "General", 25.00, 10);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public boolean isInStock() {
        return stock > 0;
    }

    public String formatLabel() {
        return String.format("[%s] %s (%s) - Rs.%.2f | Stock: %d",
                id, name, category, price, stock);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return formatLabel();
    }
}
