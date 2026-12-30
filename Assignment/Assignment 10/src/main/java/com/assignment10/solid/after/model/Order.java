package com.assignment10.solid.after.model;

/**
 * Immutable Order domain model with a minimal Builder example.
 */
public class Order {
    private final String id;
    private final String customerEmail;
    private final double amount;

    private Order(Builder builder) {
        this.id = builder.id;
        this.customerEmail = builder.customerEmail;
        this.amount = builder.amount;
    }

    public String getId() { return id; }
    public String getCustomerEmail() { return customerEmail; }
    public double getAmount() { return amount; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String id;
        private String customerEmail;
        private double amount;

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder customerEmail(String customerEmail) {
            this.customerEmail = customerEmail;
            return this;
        }

        public Builder amount(double amount) {
            this.amount = amount;
            return this;
        }

        public Order build() {
            return new Order(this);
        }
    }
}
