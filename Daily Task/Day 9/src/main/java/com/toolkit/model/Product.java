package com.toolkit.model;

import java.util.Objects;

/**
 * Product entity parsed from products.csv.
 * Implements Comparable<Product> by price ascending (tie-broken by ID) for GenericUtils.max().
 */
public final class Product implements Comparable<Product> {

    private final String id;
    private final String name;
    private final String category;
    private final double price;
    private final int stock;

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

    @Override
    public int compareTo(Product other) {
        int priceCmp = Double.compare(this.price, other.price);
        if (priceCmp != 0) {
            return priceCmp;
        }
        return this.id.compareTo(other.id);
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
        return String.format("[%s] %-22s | Cat: %-13s | Price: Rs.%7.2f | Stock: %4d",
                id, name, category, price, stock);
    }
}
