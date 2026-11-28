package com.restaurant.shared.enums;

/** Lifecycle of an order as it moves through the kitchen. */
public enum OrderStatus {
    PENDING("Pending"),
    PREPARING("Preparing"),
    READY("Ready"),
    COMPLETED("Completed");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** The next status in the flow; COMPLETED stays COMPLETED. */
    public OrderStatus next() {
        return this == COMPLETED ? COMPLETED : values()[ordinal() + 1];
    }

    public boolean isFinal() {
        return this == COMPLETED;
    }
}
