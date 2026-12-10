package com.atelier.studio.domain;

public class FittingState implements CommissionState {
    @Override
    public CommissionStage getStage() {
        return CommissionStage.FITTING;
    }

    @Override
    public CommissionState transitionTo(CommissionStage target) {
        if (target == CommissionStage.COMPLETED) {
            return new CompletedState();
        }
        throw new IllegalStageTransitionException("Cannot transition from FITTING to " + target);
    }
}
