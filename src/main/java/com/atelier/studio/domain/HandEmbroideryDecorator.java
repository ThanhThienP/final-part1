package com.atelier.studio.domain;

import java.math.BigDecimal;

public class HandEmbroideryDecorator extends GarmentDecorator {
    public HandEmbroideryDecorator(Garment wrapped, BigDecimal price, double hours) {
        super(wrapped, price, hours);
    }

    @Override
    protected SewingStep buildStep() {
        return new SewingStep(0, "EMBELLISH", "Hand Embroidery Motifs", "Satin & Stem Stitch",
                "Transfer motif with water-soluble stabilizer and execute satin and stem stitch accents.");
    }
}
