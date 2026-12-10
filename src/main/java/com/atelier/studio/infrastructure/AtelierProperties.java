package com.atelier.studio.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "atelier")
public class AtelierProperties {

    private Garments garments = new Garments();
    private Embellishments embellishments = new Embellishments();
    private Pricing pricing = new Pricing();

    public Garments getGarments() { return garments; }
    public void setGarments(Garments garments) { this.garments = garments; }
    public Embellishments getEmbellishments() { return embellishments; }
    public void setEmbellishments(Embellishments embellishments) { this.embellishments = embellishments; }
    public Pricing getPricing() { return pricing; }
    public void setPricing(Pricing pricing) { this.pricing = pricing; }

    public static class GarmentRate {
        private BigDecimal basePrice;
        private double hours;
        private double yardageMeters;
        private int seamAllowanceMm;

        public BigDecimal getBasePrice() { return basePrice; }
        public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
        public double getHours() { return hours; }
        public void setHours(double hours) { this.hours = hours; }
        public double getYardageMeters() { return yardageMeters; }
        public void setYardageMeters(double yardageMeters) { this.yardageMeters = yardageMeters; }
        public int getSeamAllowanceMm() { return seamAllowanceMm; }
        public void setSeamAllowanceMm(int seamAllowanceMm) { this.seamAllowanceMm = seamAllowanceMm; }
    }

    public static class Garments {
        private GarmentRate skirt = new GarmentRate();
        private GarmentRate dress = new GarmentRate();
        private GarmentRate jacket = new GarmentRate();
        private GarmentRate gown = new GarmentRate();

        public GarmentRate getSkirt() { return skirt; }
        public void setSkirt(GarmentRate skirt) { this.skirt = skirt; }
        public GarmentRate getDress() { return dress; }
        public void setDress(GarmentRate dress) { this.dress = dress; }
        public GarmentRate getJacket() { return jacket; }
        public void setJacket(GarmentRate jacket) { this.jacket = jacket; }
        public GarmentRate getGown() { return gown; }
        public void setGown(GarmentRate gown) { this.gown = gown; }
    }

    public static class EmbellishmentRate {
        private BigDecimal price;
        private double hours;

        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        public double getHours() { return hours; }
        public void setHours(double hours) { this.hours = hours; }
    }

    public static class Embellishments {
        private EmbellishmentRate silkLining = new EmbellishmentRate();
        private EmbellishmentRate laceTrim = new EmbellishmentRate();
        private EmbellishmentRate handEmbroidery = new EmbellishmentRate();
        private EmbellishmentRate hiddenPockets = new EmbellishmentRate();

        public EmbellishmentRate getSilkLining() { return silkLining; }
        public void setSilkLining(EmbellishmentRate silkLining) { this.silkLining = silkLining; }
        public EmbellishmentRate getLaceTrim() { return laceTrim; }
        public void setLaceTrim(EmbellishmentRate laceTrim) { this.laceTrim = laceTrim; }
        public EmbellishmentRate getHandEmbroidery() { return handEmbroidery; }
        public void setHandEmbroidery(EmbellishmentRate handEmbroidery) { this.handEmbroidery = handEmbroidery; }
        public EmbellishmentRate getHiddenPockets() { return hiddenPockets; }
        public void setHiddenPockets(EmbellishmentRate hiddenPockets) { this.hiddenPockets = hiddenPockets; }
    }

    public static class Pricing {
        private BigDecimal standardMultiplier = new BigDecimal("1.00");
        private BigDecimal rushMultiplier = new BigDecimal("1.25");
        private BigDecimal apprenticeWorkshopMultiplier = new BigDecimal("0.85");

        public BigDecimal getStandardMultiplier() { return standardMultiplier; }
        public void setStandardMultiplier(BigDecimal standardMultiplier) { this.standardMultiplier = standardMultiplier; }
        public BigDecimal getRushMultiplier() { return rushMultiplier; }
        public void setRushMultiplier(BigDecimal rushMultiplier) { this.rushMultiplier = rushMultiplier; }
        public BigDecimal getApprenticeWorkshopMultiplier() { return apprenticeWorkshopMultiplier; }
        public void setApprenticeWorkshopMultiplier(BigDecimal apprenticeWorkshopMultiplier) {
            this.apprenticeWorkshopMultiplier = apprenticeWorkshopMultiplier;
        }
    }
}
