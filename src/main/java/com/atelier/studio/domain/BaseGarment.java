package com.atelier.studio.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public abstract class BaseGarment implements Garment {
    private final GarmentType garmentType;
    private final BigDecimal basePrice;
    private final double baseHours;
    private final double yardageMeters;
    private final int seamAllowanceMm;

    protected BaseGarment(GarmentType garmentType, BigDecimal basePrice, double baseHours,
                          double yardageMeters, int seamAllowanceMm) {
        this.garmentType = garmentType;
        this.basePrice = basePrice.setScale(2, RoundingMode.HALF_UP);
        this.baseHours = baseHours;
        this.yardageMeters = yardageMeters;
        this.seamAllowanceMm = seamAllowanceMm;
    }

    @Override
    public GarmentType getGarmentType() { return garmentType; }

    @Override
    public BigDecimal getBasePrice() { return basePrice; }

    @Override
    public double getBaseHours() { return baseHours; }

    @Override
    public BigDecimal getTotalPrice() { return basePrice; }

    @Override
    public double getTotalHours() { return baseHours; }

    @Override
    public double getYardageMeters() { return yardageMeters; }

    @Override
    public int getSeamAllowanceMm() { return seamAllowanceMm; }

    @Override
    public List<SewingStep> getEmbellishmentSteps() { return List.of(); }
}
