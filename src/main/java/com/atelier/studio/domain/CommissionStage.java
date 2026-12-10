package com.atelier.studio.domain;

public enum CommissionStage {
    DRAFTED,
    CUTTING,
    SEWING,
    FITTING,
    COMPLETED,
    CANCELLED;

    public static CommissionStage fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidCommissionException("targetStage is required");
        }
        try {
            return CommissionStage.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalStageTransitionException("Unknown targetStage: " + raw);
        }
    }
}
