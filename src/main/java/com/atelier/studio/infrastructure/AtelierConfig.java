package com.atelier.studio.infrastructure;

import com.atelier.studio.domain.*;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.EnumMap;
import java.util.Map;

@Configuration
@EnableConfigurationProperties(AtelierProperties.class)
public class AtelierConfig {

    @Bean
    public GarmentFactory garmentFactory(AtelierProperties props) {
        Map<GarmentType, GarmentSpec> garmentSpecs = new EnumMap<>(GarmentType.class);
        garmentSpecs.put(GarmentType.SKIRT, toSpec(props.getGarments().getSkirt()));
        garmentSpecs.put(GarmentType.DRESS, toSpec(props.getGarments().getDress()));
        garmentSpecs.put(GarmentType.JACKET, toSpec(props.getGarments().getJacket()));
        garmentSpecs.put(GarmentType.GOWN, toSpec(props.getGarments().getGown()));

        Map<EmbellishmentType, EmbellishmentSpec> embellishmentSpecs = new EnumMap<>(EmbellishmentType.class);
        embellishmentSpecs.put(EmbellishmentType.SILK_LINING, toSpec(props.getEmbellishments().getSilkLining()));
        embellishmentSpecs.put(EmbellishmentType.LACE_TRIM, toSpec(props.getEmbellishments().getLaceTrim()));
        embellishmentSpecs.put(EmbellishmentType.HAND_EMBROIDERY, toSpec(props.getEmbellishments().getHandEmbroidery()));
        embellishmentSpecs.put(EmbellishmentType.HIDDEN_POCKETS, toSpec(props.getEmbellishments().getHiddenPockets()));

        return new GarmentFactory(garmentSpecs, embellishmentSpecs);
    }

    @Bean
    public Map<PricingTier, PricingStrategy> pricingStrategies(AtelierProperties props) {
        Map<PricingTier, PricingStrategy> map = new EnumMap<>(PricingTier.class);
        map.put(PricingTier.STANDARD, new StandardAtelierPricing(props.getPricing().getStandardMultiplier()));
        map.put(PricingTier.RUSH, new RushOrderPricing(props.getPricing().getRushMultiplier()));
        map.put(PricingTier.APPRENTICE_WORKSHOP,
                new ApprenticeWorkshopPricing(props.getPricing().getApprenticeWorkshopMultiplier()));
        return map;
    }

    private GarmentSpec toSpec(AtelierProperties.GarmentRate rate) {
        return new GarmentSpec(rate.getBasePrice(), rate.getHours(), rate.getYardageMeters(), rate.getSeamAllowanceMm());
    }

    private EmbellishmentSpec toSpec(AtelierProperties.EmbellishmentRate rate) {
        return new EmbellishmentSpec(rate.getPrice(), rate.getHours());
    }
}
