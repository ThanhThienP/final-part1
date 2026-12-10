package com.atelier.studio.domain;

import java.util.List;
import java.util.Map;

public class GarmentFactory {

    private final Map<GarmentType, GarmentSpec> garmentSpecs;
    private final Map<EmbellishmentType, EmbellishmentSpec> embellishmentSpecs;

    public GarmentFactory(Map<GarmentType, GarmentSpec> garmentSpecs,
                          Map<EmbellishmentType, EmbellishmentSpec> embellishmentSpecs) {
        this.garmentSpecs = Map.copyOf(garmentSpecs);
        this.embellishmentSpecs = Map.copyOf(embellishmentSpecs);
    }

    public Garment createGarment(GarmentType type) {
        GarmentSpec spec = garmentSpecs.get(type);
        if (spec == null) {
            throw new InvalidCommissionException("Missing configuration for garmentType: " + type);
        }
        return switch (type) {
            case SKIRT -> new Skirt(spec.basePrice(), spec.hours(), spec.yardageMeters(), spec.seamAllowanceMm());
            case DRESS -> new Dress(spec.basePrice(), spec.hours(), spec.yardageMeters(), spec.seamAllowanceMm());
            case JACKET -> new Jacket(spec.basePrice(), spec.hours(), spec.yardageMeters(), spec.seamAllowanceMm());
            case GOWN -> new Gown(spec.basePrice(), spec.hours(), spec.yardageMeters(), spec.seamAllowanceMm());
        };
    }

    public Garment createDecoratedGarment(GarmentType type, List<EmbellishmentType> embellishments) {
        Garment garment = createGarment(type);
        for (EmbellishmentType emb : embellishments) {
            EmbellishmentSpec spec = embellishmentSpecs.get(emb);
            if (spec == null) {
                throw new InvalidCommissionException("Missing configuration for embellishment: " + emb);
            }
            garment = switch (emb) {
                case SILK_LINING -> new SilkLiningDecorator(garment, spec.price(), spec.hours());
                case LACE_TRIM -> new LaceTrimDecorator(garment, spec.price(), spec.hours());
                case HAND_EMBROIDERY -> new HandEmbroideryDecorator(garment, spec.price(), spec.hours());
                case HIDDEN_POCKETS -> new HiddenPocketsDecorator(garment, spec.price(), spec.hours());
            };
        }
        return garment;
    }

    public SewingGuideTemplate createGuideTemplate(GarmentType type) {
        return switch (type) {
            case SKIRT -> new SkirtSewingGuide();
            case DRESS -> new DressSewingGuide();
            case JACKET -> new JacketSewingGuide();
            case GOWN -> new GownSewingGuide();
        };
    }
}
