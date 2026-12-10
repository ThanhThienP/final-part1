package com.atelier.studio.domain;

import java.util.List;

public class SkirtSewingGuide extends SewingGuideTemplate {
    @Override
    protected List<SewingStep> constructGarmentSteps(Measurements m) {
        return List.of(
                new SewingStep(0, "CONSTRUCT", "Sew Skirt Darts & Side Seams", "Lockstitch (2.5mm)",
                        "Sew waist darts toward hip (" + m.getHipCm() + "cm) and join front/back panels."),
                new SewingStep(0, "CONSTRUCT", "Install Zipper & Waistband", "Zipper Foot Straight Stitch",
                        "Insert concealed side zipper and attach interfaced waistband to " + m.getWaistCm() + "cm.")
        );
    }

    @Override
    protected String pressingAndFitNotes(Measurements m) {
        return "Press waist darts toward center, check hip ease, and blind-hem skirt to " + m.getLengthCm() + "cm.";
    }
}
