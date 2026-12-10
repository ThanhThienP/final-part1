package com.atelier.studio.domain;

public enum PricingTier {
    STANDARD,
    RUSH,
    APPRENTICE_WORKSHOP;

    public static PricingTier fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidCommissionException("pricingTier is required");
        }
        try {
            return PricingTier.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new InvalidCommissionException("Unknown pricingTier: " + raw);
        }
    }
}
