package com.atelier.studio.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class DomainPatternsUnitTest {

    private final GarmentFactory factory = new GarmentFactory(
            Map.of(
                    GarmentType.SKIRT, new GarmentSpec(new BigDecimal("85.00"), 4.0, 1.8, 15),
                    GarmentType.DRESS, new GarmentSpec(new BigDecimal("160.00"), 8.0, 3.0, 15),
                    GarmentType.JACKET, new GarmentSpec(new BigDecimal("220.00"), 12.0, 2.5, 15),
                    GarmentType.GOWN, new GarmentSpec(new BigDecimal("380.00"), 20.0, 5.0, 20)
            ),
            Map.of(
                    EmbellishmentType.SILK_LINING, new EmbellishmentSpec(new BigDecimal("45.00"), 2.0),
                    EmbellishmentType.LACE_TRIM, new EmbellishmentSpec(new BigDecimal("30.00"), 1.5),
                    EmbellishmentType.HAND_EMBROIDERY, new EmbellishmentSpec(new BigDecimal("75.00"), 4.0),
                    EmbellishmentType.HIDDEN_POCKETS, new EmbellishmentSpec(new BigDecimal("20.00"), 1.0)
            )
    );

    @Test
    void factoryMethodCreatesConfiguredGarments() {
        Garment gown = factory.createGarment(GarmentType.GOWN);
        assertThat(gown).isInstanceOf(Gown.class);
        assertThat(gown.getBasePrice()).isEqualByComparingTo("380.00");
        assertThat(gown.getYardageMeters()).isEqualTo(5.0);
        assertThat(gown.getSeamAllowanceMm()).isEqualTo(20);
    }

    @Test
    void decoratorComposesEmbellishmentPriceHoursAndSteps() {
        Garment decorated = factory.createDecoratedGarment(
                GarmentType.DRESS,
                List.of(EmbellishmentType.SILK_LINING, EmbellishmentType.LACE_TRIM, EmbellishmentType.HAND_EMBROIDERY)
        );
        assertThat(decorated.getBasePrice()).isEqualByComparingTo("160.00");
        assertThat(decorated.getTotalPrice()).isEqualByComparingTo("310.00");
        assertThat(decorated.getTotalHours()).isEqualTo(15.5);
        assertThat(decorated.getEmbellishmentSteps()).hasSize(3);
    }

    @Test
    void templateMethodGeneratesAllSixPhases() {
        Garment jacket = factory.createDecoratedGarment(GarmentType.JACKET, List.of());
        SewingGuideTemplate template = factory.createGuideTemplate(GarmentType.JACKET);
        SewingGuide guide = template.generateGuide("c-1", jacket, "Wool Tweed",
                new Measurements(96, 80, 100, 72));

        assertThat(guide.getSteps())
                .extracting(SewingStep::getPhase)
                .containsExactly("MEASURE", "PREWASH_LAYOUT", "CUT", "CONSTRUCT", "CONSTRUCT", "EMBELLISH", "PRESS_FIT");
        assertThat(guide.getSteps().get(0).getStepNumber()).isEqualTo(1);
        assertThat(guide.getSteps().get(6).getStepNumber()).isEqualTo(7);
    }

    @Test
    void pricingStrategiesApplyTierMultipliers() {
        BigDecimal subtotal = new BigDecimal("200.00");
        assertThat(new StandardAtelierPricing(new BigDecimal("1.00")).calculateFinalTotal(subtotal))
                .isEqualByComparingTo("200.00");
        assertThat(new RushOrderPricing(new BigDecimal("1.25")).calculateFinalTotal(subtotal))
                .isEqualByComparingTo("250.00");
        assertThat(new ApprenticeWorkshopPricing(new BigDecimal("0.85")).calculateFinalTotal(subtotal))
                .isEqualByComparingTo("170.00");
    }

    @Test
    void statePatternEnforcesTransitionsAndCancellationRules() {
        CommissionState state = new DraftedState();
        state = state.transitionTo(CommissionStage.CUTTING);
        state = state.transitionTo(CommissionStage.SEWING);
        state = state.transitionTo(CommissionStage.FITTING);

        CommissionState fitting = state;
        assertThatThrownBy(() -> fitting.transitionTo(CommissionStage.CANCELLED))
                .isInstanceOf(IllegalStageTransitionException.class);

        CommissionState completed = fitting.transitionTo(CommissionStage.COMPLETED);
        assertThat(completed.getStage()).isEqualTo(CommissionStage.COMPLETED);
        assertThatThrownBy(() -> completed.transitionTo(CommissionStage.DRAFTED))
                .isInstanceOf(IllegalStageTransitionException.class);

        CommissionState cancelledFromSewing = new SewingState().transitionTo(CommissionStage.CANCELLED);
        assertThat(cancelledFromSewing.getStage()).isEqualTo(CommissionStage.CANCELLED);
    }

    @Test
    void builderValidatesRequiredFields() {
        Garment skirt = factory.createGarment(GarmentType.SKIRT);
        SewingGuide guide = factory.createGuideTemplate(GarmentType.SKIRT)
                .generateGuide("c-2", skirt, "Cotton", new Measurements(84, 66, 92, 65));

        assertThatThrownBy(() -> GarmentCommission.builder()
                .clientName("   ")
                .fabric("Cotton")
                .measurements(new Measurements(84, 66, 92, 65))
                .decoratedGarment(skirt)
                .pricing(PricingTier.STANDARD, new BigDecimal("85.00"))
                .sewingGuide(guide)
                .build())
                .isInstanceOf(InvalidCommissionException.class);
    }
}
