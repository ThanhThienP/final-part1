package com.atelier.studio.domain;

import java.math.BigDecimal;

public record GarmentSpec(BigDecimal basePrice, double hours, double yardageMeters, int seamAllowanceMm) {
}
