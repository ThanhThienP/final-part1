package com.atelier.studio.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class RushOrderPricing implements PricingStrategy {
    private final BigDecimal multiplier;

    public RushOrderPricing(BigDecimal multiplier) {
        this.multiplier = multiplier;
    }

    @Override
    public PricingTier getTier() {
        return PricingTier.RUSH;
    }

    @Override
    public BigDecimal calculateFinalTotal(BigDecimal subtotal) {
        return subtotal.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }
}
