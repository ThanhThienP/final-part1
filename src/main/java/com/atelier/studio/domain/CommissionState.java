package com.atelier.studio.domain;

public interface CommissionState {
    CommissionStage getStage();
    CommissionState transitionTo(CommissionStage target);
}
