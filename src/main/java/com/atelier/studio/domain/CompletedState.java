package com.atelier.studio.domain;

public class CompletedState implements CommissionState {
    @Override
    public CommissionStage getStage() {
        return CommissionStage.COMPLETED;
    }

    @Override
    public CommissionState transitionTo(CommissionStage target) {
        throw new IllegalStageTransitionException("Cannot transition from terminal state COMPLETED to " + target);
    }
}
