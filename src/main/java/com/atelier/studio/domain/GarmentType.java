package com.atelier.studio.domain;

public enum GarmentType {
    SKIRT,
    DRESS,
    JACKET,
    GOWN;

    public static GarmentType fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidCommissionException("garmentType is required");
        }
        try {
            return GarmentType.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new InvalidCommissionException("Unknown garmentType: " + raw);
        }
    }
}
