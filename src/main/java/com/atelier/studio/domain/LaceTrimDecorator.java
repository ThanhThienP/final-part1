package com.atelier.studio.domain;

import java.math.BigDecimal;

public class LaceTrimDecorator extends GarmentDecorator {
    public LaceTrimDecorator(Garment wrapped, BigDecimal price, double hours) {
        super(wrapped, price, hours);
    }

    @Override
    protected SewingStep buildStep() {
        return new SewingStep(0, "EMBELLISH", "Apply Lace Trim", "Zigzag / Whipstitch",
                "Pin scalloped lace trim with 3mm ease along neckline and hem, then secure invisibly.");
    }
}
