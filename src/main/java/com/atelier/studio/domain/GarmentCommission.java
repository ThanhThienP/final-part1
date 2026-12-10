package com.atelier.studio.domain;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class GarmentCommission {
    private final String id;
    private final String clientName;
    private final GarmentType garmentType;
    private final String fabric;
    private final Measurements measurements;
    private final List<EmbellishmentType> embellishments;
    private final BigDecimal basePrice;
    private final BigDecimal embellishmentTotal;
    private final BigDecimal subtotal;
    private final PricingTier pricingTier;
    private final BigDecimal finalTotal;
    private final double estimatedHours;
    private final Instant createdAt;

    @JsonIgnore
    private final SewingGuide sewingGuide;

    @JsonIgnore
    private CommissionState state;

    private GarmentCommission(Builder builder) {
        this.id = builder.id;
        this.clientName = builder.clientName;
        this.garmentType = builder.garmentType;
        this.fabric = builder.fabric;
        this.measurements = builder.measurements;
        this.embellishments = List.copyOf(builder.embellishments);
        this.basePrice = builder.basePrice.setScale(2, RoundingMode.HALF_UP);
        this.embellishmentTotal = builder.embellishmentTotal.setScale(2, RoundingMode.HALF_UP);
        this.subtotal = builder.subtotal.setScale(2, RoundingMode.HALF_UP);
        this.pricingTier = builder.pricingTier;
        this.finalTotal = builder.finalTotal.setScale(2, RoundingMode.HALF_UP);
        this.estimatedHours = builder.estimatedHours;
        this.sewingGuide = builder.sewingGuide;
        this.state = new DraftedState();
        this.createdAt = builder.createdAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public synchronized CommissionStageChangedEvent transitionTo(CommissionStage targetStage) {
        CommissionStage previous = state.getStage();
        this.state = state.transitionTo(targetStage);
        return new CommissionStageChangedEvent(id, clientName, garmentType, previous, state.getStage());
    }

    public String getId() { return id; }
    public String getClientName() { return clientName; }
    public GarmentType getGarmentType() { return garmentType; }
    public String getFabric() { return fabric; }
    public Measurements getMeasurements() { return measurements; }
    public List<EmbellishmentType> getEmbellishments() { return embellishments; }
    public BigDecimal getBasePrice() { return basePrice; }
    public BigDecimal getEmbellishmentTotal() { return embellishmentTotal; }
    public BigDecimal getSubtotal() { return subtotal; }
    public PricingTier getPricingTier() { return pricingTier; }
    public BigDecimal getFinalTotal() { return finalTotal; }
    public double getEstimatedHours() { return estimatedHours; }
    public Instant getCreatedAt() { return createdAt; }
    public SewingGuide getSewingGuide() { return sewingGuide; }

    @JsonGetter("stage")
    public synchronized CommissionStage getStage() {
        return state.getStage();
    }

    public static class Builder {
        private String id = UUID.randomUUID().toString();
        private String clientName;
        private GarmentType garmentType;
        private String fabric;
        private Measurements measurements;
        private List<EmbellishmentType> embellishments = List.of();
        private BigDecimal basePrice;
        private BigDecimal embellishmentTotal;
        private BigDecimal subtotal;
        private PricingTier pricingTier;
        private BigDecimal finalTotal;
        private double estimatedHours;
        private SewingGuide sewingGuide;
        private Instant createdAt = Instant.now();

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder clientName(String clientName) {
            this.clientName = clientName;
            return this;
        }

        public Builder fabric(String fabric) {
            this.fabric = fabric;
            return this;
        }

        public Builder measurements(Measurements measurements) {
            this.measurements = measurements;
            return this;
        }

        public Builder embellishments(List<EmbellishmentType> embellishments) {
            this.embellishments = embellishments == null ? List.of() : List.copyOf(embellishments);
            return this;
        }

        public Builder decoratedGarment(Garment garment) {
            this.garmentType = garment.getGarmentType();
            this.basePrice = garment.getBasePrice();
            this.subtotal = garment.getTotalPrice();
            this.embellishmentTotal = this.subtotal.subtract(this.basePrice);
            this.estimatedHours = garment.getTotalHours();
            return this;
        }

        public Builder pricing(PricingTier pricingTier, BigDecimal finalTotal) {
            this.pricingTier = pricingTier;
            this.finalTotal = finalTotal;
            return this;
        }

        public Builder sewingGuide(SewingGuide sewingGuide) {
            this.sewingGuide = sewingGuide;
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public GarmentCommission build() {
            if (clientName == null || clientName.isBlank()) {
                throw new InvalidCommissionException("clientName must not be blank");
            }
            if (fabric == null || fabric.isBlank()) {
                throw new InvalidCommissionException("fabric must not be blank");
            }
            if (measurements == null || measurements.getBustCm() <= 0 || measurements.getWaistCm() <= 0
                    || measurements.getHipCm() <= 0 || measurements.getLengthCm() <= 0) {
                throw new InvalidCommissionException("All body measurements must be greater than 0");
            }
            if (garmentType == null || basePrice == null || subtotal == null) {
                throw new InvalidCommissionException("Garment details are required");
            }
            if (pricingTier == null || finalTotal == null) {
                throw new InvalidCommissionException("Pricing details are required");
            }
            if (sewingGuide == null) {
                throw new InvalidCommissionException("Sewing guide is required");
            }
            this.clientName = clientName.trim();
            this.fabric = fabric.trim();
            return new GarmentCommission(this);
        }
    }
}
