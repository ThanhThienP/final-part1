package com.atelier.studio.domain;

import java.math.BigDecimal;

public class Dress extends BaseGarment {
    public Dress(BigDecimal basePrice, double baseHours, double yardageMeters, int seamAllowanceMm) {
        super(GarmentType.DRESS, basePrice, baseHours, yardageMeters, seamAllowanceMm);
    }
}
