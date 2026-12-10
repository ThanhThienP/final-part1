package com.atelier.studio.domain;

import java.math.BigDecimal;

public class HiddenPocketsDecorator extends GarmentDecorator {
    public HiddenPocketsDecorator(Garment wrapped, BigDecimal price, double hours) {
        super(wrapped, price, hours);
    }

    @Override
    protected SewingStep buildStep() {
        return new SewingStep(0, "EMBELLISH", "Insert Hidden In-Seam Pockets", "Reinforced Straight Stitch",
                "Staystitch pocket opening along side seams, attach pocket bags, and understitch cleanly.");
    }
}
