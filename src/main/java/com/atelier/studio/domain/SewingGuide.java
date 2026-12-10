package com.atelier.studio.domain;

import java.util.List;

public class SewingGuide {
    private String commissionId;
    private String garmentType;
    private String fabric;
    private double estimatedYardageMeters;
    private int seamAllowanceMm;
    private List<SewingStep> steps;

    public SewingGuide(String commissionId, String garmentType, String fabric,
                       double estimatedYardageMeters, int seamAllowanceMm, List<SewingStep> steps) {
        this.commissionId = commissionId;
        this.garmentType = garmentType;
        this.fabric = fabric;
        this.estimatedYardageMeters = estimatedYardageMeters;
        this.seamAllowanceMm = seamAllowanceMm;
        this.steps = steps;
    }

    public String getCommissionId() { return commissionId; }
    public String getGarmentType() { return garmentType; }
    public String getFabric() { return fabric; }
    public double getEstimatedYardageMeters() { return estimatedYardageMeters; }
    public int getSeamAllowanceMm() { return seamAllowanceMm; }
    public List<SewingStep> getSteps() { return steps; }
}
