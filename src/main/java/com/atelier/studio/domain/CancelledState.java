package com.atelier.studio.domain;

public class CancelledState implements CommissionState {
    @Override
    public CommissionStage getStage() {
        return CommissionStage.CANCELLED;
    }

    @Override
    public CommissionState transitionTo(CommissionStage target) {
        throw new IllegalStageTransitionException("Cannot transition from terminal state CANCELLED to " + target);
    }
}
