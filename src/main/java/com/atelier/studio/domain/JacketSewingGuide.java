package com.atelier.studio.domain;

import java.util.List;

public class JacketSewingGuide extends SewingGuideTemplate {
    @Override
    protected List<SewingStep> constructGarmentSteps(Measurements m) {
        return List.of(
                new SewingStep(0, "CONSTRUCT", "Tailor Princess Seams & Collar", "Lockstitch + Pad Stitch",
                        "Assemble canvas-interfaced fronts, princess seams for " + m.getBustCm() + "cm chest, and notched collar."),
                new SewingStep(0, "CONSTRUCT", "Set In Two-Piece Sleeves", "Ease Basting + Lockstitch",
                        "Ease sleeve cap into armscye with shoulder pad support.")
        );
    }

    @Override
    protected String pressingAndFitNotes(Measurements m) {
        return "Steam collar roll over sleeve board, set lapel crease, and finish sleeve/jacket length at " + m.getLengthCm() + "cm.";
    }
}
