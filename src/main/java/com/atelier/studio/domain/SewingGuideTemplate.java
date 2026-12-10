package com.atelier.studio.domain;

import java.util.ArrayList;
import java.util.List;

public abstract class SewingGuideTemplate {

    public final SewingGuide generateGuide(String commissionId, Garment garment, String fabric, Measurements m) {
        List<SewingStep> rawSteps = new ArrayList<>();

        // Phase 1: Measure
        rawSteps.add(new SewingStep(0, "MEASURE", "Verify Client Measurements", "Basting",
                "Check bust=" + m.getBustCm() + "cm, waist=" + m.getWaistCm()
                        + "cm, hip=" + m.getHipCm() + "cm, length=" + m.getLengthCm() + "cm against pattern."));

        // Phase 2: Pre-wash & Layout
        rawSteps.add(new SewingStep(0, "PREWASH_LAYOUT", "Pre-wash & Pattern Layout", "None",
                "Pre-wash " + fabric + ", steam flat, and align grainline across "
                        + garment.getYardageMeters() + "m of fabric."));

        // Phase 3: Cut
        rawSteps.add(new SewingStep(0, "CUT", "Cut Pattern Pieces", "Tracing Wheel",
                "Cut all " + garment.getGarmentType().name().toLowerCase() + " panels with "
                        + garment.getSeamAllowanceMm() + "mm seam allowance."));

        // Phase 4: Garment Construction & Stitches (subclass hook)
        rawSteps.addAll(constructGarmentSteps(m));

        // Phase 5: Embellishment Finishing
        List<SewingStep> embellishmentSteps = garment.getEmbellishmentSteps();
        if (embellishmentSteps.isEmpty()) {
            rawSteps.add(new SewingStep(0, "EMBELLISH", "Standard Seam Finishing", "Overlock",
                    "Serge and press interior seam allowances flat."));
        } else {
            rawSteps.addAll(embellishmentSteps);
        }

        // Phase 6: Press & Fit (subclass hook)
        rawSteps.add(new SewingStep(0, "PRESS_FIT", "Final Press & Fitting Check", "Blind Hem",
                pressingAndFitNotes(m)));

        List<SewingStep> numbered = new ArrayList<>(rawSteps.size());
        for (int i = 0; i < rawSteps.size(); i++) {
            SewingStep s = rawSteps.get(i);
            numbered.add(new SewingStep(i + 1, s.getPhase(), s.getTitle(), s.getStitchType(), s.getInstructions()));
        }

        return new SewingGuide(
                commissionId,
                garment.getGarmentType().name(),
                fabric,
                garment.getYardageMeters(),
                garment.getSeamAllowanceMm(),
                List.copyOf(numbered)
        );
    }

    protected abstract List<SewingStep> constructGarmentSteps(Measurements m);

    protected abstract String pressingAndFitNotes(Measurements m);
}
