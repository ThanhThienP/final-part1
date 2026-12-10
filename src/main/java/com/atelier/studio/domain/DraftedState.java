package com.atelier.studio.domain;

public class DraftedState implements CommissionState {
    @Override
    public CommissionStage getStage() {
        return CommissionStage.DRAFTED;
    }

    @Override
    public CommissionState transitionTo(CommissionStage target) {
        if (target == CommissionStage.CUTTING) {
            return new CuttingState();
        }
        if (target == CommissionStage.CANCELLED) {
            return new CancelledState();
        }
        throw new IllegalStageTransitionException("Cannot transition from DRAFTED to " + target);
    }
}
