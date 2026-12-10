package com.atelier.studio.domain;

public class SewingState implements CommissionState {
    @Override
    public CommissionStage getStage() {
        return CommissionStage.SEWING;
    }

    @Override
    public CommissionState transitionTo(CommissionStage target) {
        if (target == CommissionStage.FITTING) {
            return new FittingState();
        }
        if (target == CommissionStage.CANCELLED) {
            return new CancelledState();
        }
        throw new IllegalStageTransitionException("Cannot transition from SEWING to " + target);
    }
}
