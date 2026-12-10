package com.atelier.studio.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class GarmentCommission {
    private String id;
    private String clientName;
    private String garmentType;
    private String fabric;
    private Measurements measurements;
    private List<String> embellishments;
    private BigDecimal basePrice;
    private BigDecimal embellishmentTotal;
    private BigDecimal subtotal;
    private String pricingTier;
    private BigDecimal finalTotal;
    private double estimatedHours;
    private String stage;
    private Instant createdAt;

    public GarmentCommission() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public String getGarmentType() { return garmentType; }
    public void setGarmentType(String garmentType) { this.garmentType = garmentType; }
    public String getFabric() { return fabric; }
    public void setFabric(String fabric) { this.fabric = fabric; }
    public Measurements getMeasurements() { return measurements; }
    public void setMeasurements(Measurements measurements) { this.measurements = measurements; }
    public List<String> getEmbellishments() { return embellishments; }
    public void setEmbellishments(List<String> embellishments) { this.embellishments = embellishments; }
    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
    public BigDecimal getEmbellishmentTotal() { return embellishmentTotal; }
    public void setEmbellishmentTotal(BigDecimal embellishmentTotal) { this.embellishmentTotal = embellishmentTotal; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public String getPricingTier() { return pricingTier; }
    public void setPricingTier(String pricingTier) { this.pricingTier = pricingTier; }
    public BigDecimal getFinalTotal() { return finalTotal; }
    public void setFinalTotal(BigDecimal finalTotal) { this.finalTotal = finalTotal; }
    public double getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(double estimatedHours) { this.estimatedHours = estimatedHours; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
