package com.atelier.studio.web;

import com.atelier.studio.domain.Measurements;

import java.util.List;

public class CreateCommissionRequest {
    private String clientName;
    private String garmentType;
    private String fabric;
    private Measurements measurements;
    private List<String> embellishments;
    private String pricingTier;

    public CreateCommissionRequest() {
    }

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
    public String getPricingTier() { return pricingTier; }
    public void setPricingTier(String pricingTier) { this.pricingTier = pricingTier; }
}
