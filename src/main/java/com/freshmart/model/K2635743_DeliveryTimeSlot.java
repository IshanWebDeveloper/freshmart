package com.freshmart.model;

/** The three delivery windows a customer can choose (assumption A6). */
public enum K2635743_DeliveryTimeSlot {
    MORNING("Morning 08:00-12:00"),
    AFTERNOON("Afternoon 12:00-16:00"),
    EVENING("Evening 16:00-20:00");

    private final String label;

    K2635743_DeliveryTimeSlot(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
