package com.atelier.studio.web;

public class StageTransitionRequest {
    private String targetStage;

    public StageTransitionRequest() {
    }

    public StageTransitionRequest(String targetStage) {
        this.targetStage = targetStage;
    }

    public String getTargetStage() { return targetStage; }
    public void setTargetStage(String targetStage) { this.targetStage = targetStage; }
}
