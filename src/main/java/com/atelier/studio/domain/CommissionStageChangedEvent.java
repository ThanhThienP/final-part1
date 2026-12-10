package com.atelier.studio.domain;

public record CommissionStageChangedEvent(
        String commissionId,
        String clientName,
        GarmentType garmentType,
        CommissionStage previousStage,
        CommissionStage newStage) {
}
