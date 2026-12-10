package com.atelier.studio.domain;

import java.math.BigDecimal;

public class Jacket extends BaseGarment {
    public Jacket(BigDecimal basePrice, double baseHours, double yardageMeters, int seamAllowanceMm) {
        super(GarmentType.JACKET, basePrice, baseHours, yardageMeters, seamAllowanceMm);
    }
}
