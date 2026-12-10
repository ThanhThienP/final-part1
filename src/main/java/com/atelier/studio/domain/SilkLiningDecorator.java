package com.atelier.studio.domain;

import java.math.BigDecimal;

public class SilkLiningDecorator extends GarmentDecorator {
    public SilkLiningDecorator(Garment wrapped, BigDecimal price, double hours) {
        super(wrapped, price, hours);
    }

    @Override
    protected SewingStep buildStep() {
        return new SewingStep(0, "EMBELLISH", "Attach Silk Lining", "Slip Stitch",
                "Cut silk lining using shell pattern, assemble seams, and anchor cleanly to facings and hem.");
    }
}
