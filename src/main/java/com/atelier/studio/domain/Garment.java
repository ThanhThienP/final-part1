package com.atelier.studio.domain;

import java.math.BigDecimal;
import java.util.List;

public interface Garment {
    GarmentType getGarmentType();
    BigDecimal getBasePrice();
    double getBaseHours();
    BigDecimal getTotalPrice();
    double getTotalHours();
    double getYardageMeters();
    int getSeamAllowanceMm();
    List<SewingStep> getEmbellishmentSteps();
}
