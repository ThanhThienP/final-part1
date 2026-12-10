package com.atelier.studio.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public abstract class GarmentDecorator implements Garment {
    protected final Garment wrapped;
    private final BigDecimal addonPrice;
    private final double addonHours;

    protected GarmentDecorator(Garment wrapped, BigDecimal addonPrice, double addonHours) {
        this.wrapped = wrapped;
        this.addonPrice = addonPrice.setScale(2, RoundingMode.HALF_UP);
        this.addonHours = addonHours;
    }

    @Override
    public GarmentType getGarmentType() { return wrapped.getGarmentType(); }

    @Override
    public BigDecimal getBasePrice() { return wrapped.getBasePrice(); }

    @Override
    public double getBaseHours() { return wrapped.getBaseHours(); }

    @Override
    public BigDecimal getTotalPrice() {
        return wrapped.getTotalPrice().add(addonPrice).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public double getTotalHours() {
        return wrapped.getTotalHours() + addonHours;
    }

    @Override
    public double getYardageMeters() { return wrapped.getYardageMeters(); }

    @Override
    public int getSeamAllowanceMm() { return wrapped.getSeamAllowanceMm(); }

    @Override
    public List<SewingStep> getEmbellishmentSteps() {
        List<SewingStep> steps = new ArrayList<>(wrapped.getEmbellishmentSteps());
        steps.add(buildStep());
        return List.copyOf(steps);
    }

    protected abstract SewingStep buildStep();
}
