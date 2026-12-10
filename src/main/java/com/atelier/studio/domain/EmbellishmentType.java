package com.atelier.studio.domain;

public enum EmbellishmentType {
    SILK_LINING,
    LACE_TRIM,
    HAND_EMBROIDERY,
    HIDDEN_POCKETS;

    public static EmbellishmentType fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidCommissionException("Embellishment must not be blank");
        }
        try {
            return EmbellishmentType.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new InvalidCommissionException("Unknown embellishment: " + raw);
        }
    }
}
