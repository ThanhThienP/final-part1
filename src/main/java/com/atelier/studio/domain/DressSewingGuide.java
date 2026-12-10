package com.atelier.studio.domain;

import java.util.List;

public class DressSewingGuide extends SewingGuideTemplate {
    @Override
    protected List<SewingStep> constructGarmentSteps(Measurements m) {
        return List.of(
                new SewingStep(0, "CONSTRUCT", "Sew Bust & Waist Darts", "Lockstitch (2.5mm)",
                        "Shape bodice using bust (" + m.getBustCm() + "cm) and waist (" + m.getWaistCm() + "cm) darts."),
                new SewingStep(0, "CONSTRUCT", "Join Bodice, Skirt & Invisible Zipper", "Concealed Zipper Foot",
                        "Join bodice to skirt at waistline and install invisible center-back zipper.")
        );
    }

    @Override
    protected String pressingAndFitNotes(Measurements m) {
        return "Press bust darts over tailor's ham, check shoulder balance, and hem dress to " + m.getLengthCm() + "cm.";
    }
}
