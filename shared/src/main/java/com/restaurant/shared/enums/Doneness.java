package com.restaurant.shared.enums;

/** Cooking level for steaks, burgers and lamb. */
public enum Doneness {
    RARE("Rare"),
    MEDIUM_RARE("Medium Rare"),
    MEDIUM("Medium"),
    MEDIUM_WELL("Medium Well"),
    WELL_DONE("Well Done");

    private final String label;

    Doneness(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
