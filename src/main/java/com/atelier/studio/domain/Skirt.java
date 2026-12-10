package com.atelier.studio.domain;

import java.math.BigDecimal;

public class Skirt extends BaseGarment {
    public Skirt(BigDecimal basePrice, double baseHours, double yardageMeters, int seamAllowanceMm) {
        super(GarmentType.SKIRT, basePrice, baseHours, yardageMeters, seamAllowanceMm);
    }
}
