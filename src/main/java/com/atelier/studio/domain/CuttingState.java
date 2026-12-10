package com.atelier.studio.domain;

public class CuttingState implements CommissionState {
    @Override
    public CommissionStage getStage() {
        return CommissionStage.CUTTING;
    }

    @Override
    public CommissionState transitionTo(CommissionStage target) {
        if (target == CommissionStage.SEWING) {
            return new SewingState();
        }
        if (target == CommissionStage.CANCELLED) {
            return new CancelledState();
        }
        throw new IllegalStageTransitionException("Cannot transition from CUTTING to " + target);
    }
}
