package com.atelier.studio.domain;

import java.math.BigDecimal;

public interface PricingStrategy {
    PricingTier getTier();
    BigDecimal calculateFinalTotal(BigDecimal subtotal);
}
