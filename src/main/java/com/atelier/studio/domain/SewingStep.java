package com.atelier.studio.domain;

import java.util.List;

public class SewingStep {
    private int stepNumber;
    private String phase;
    private String title;
    private String stitchType;
    private String instructions;

    public SewingStep() {
    }

    public SewingStep(int stepNumber, String phase, String title, String stitchType, String instructions) {
        this.stepNumber = stepNumber;
        this.phase = phase;
        this.title = title;
        this.stitchType = stitchType;
        this.instructions = instructions;
    }

    public int getStepNumber() { return stepNumber; }
    public String getPhase() { return phase; }
    public String getTitle() { return title; }
    public String getStitchType() { return stitchType; }
    public String getInstructions() { return instructions; }
}
