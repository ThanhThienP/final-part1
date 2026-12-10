package com.atelier.studio.domain;

import java.util.List;

public class GownSewingGuide extends SewingGuideTemplate {
    @Override
    protected List<SewingStep> constructGarmentSteps(Measurements m) {
        return List.of(
                new SewingStep(0, "CONSTRUCT", "Construct Boned Bodice", "Triple-Pass Straight Stitch",
                        "Stitch boning channels around " + m.getBustCm() + "cm bust and " + m.getWaistCm() + "cm waist."),
                new SewingStep(0, "CONSTRUCT", "Assemble Full-Length Skirt Panels", "French Seam",
                        "Join multi-gore panels over " + m.getHipCm() + "cm hip and finish center-back closure.")
        );
    }

    @Override
    protected String pressingAndFitNotes(Measurements m) {
        return "Press seams on silk organza press cloth, verify train drape, and level horsehair hem at " + m.getLengthCm() + "cm.";
    }
}
