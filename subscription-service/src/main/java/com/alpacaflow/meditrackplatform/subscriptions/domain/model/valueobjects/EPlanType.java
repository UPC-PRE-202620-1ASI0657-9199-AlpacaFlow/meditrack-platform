package com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects;

/**
 * Plans offered by MediTrack (US08, US09, US10).
 */
public enum EPlanType {
    FREE,
    PREMIUM,
    ENTERPRISE;

    public static EPlanType from(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Plan type is required");
        try {
            return EPlanType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown plan type: %s. Use FREE, PREMIUM or ENTERPRISE".formatted(value));
        }
    }
}
