package com.atelier.studio.domain;

import java.math.BigDecimal;

public class Gown extends BaseGarment {
    public Gown(BigDecimal basePrice, double baseHours, double yardageMeters, int seamAllowanceMm) {
        super(GarmentType.GOWN, basePrice, baseHours, yardageMeters, seamAllowanceMm);
    }
}
