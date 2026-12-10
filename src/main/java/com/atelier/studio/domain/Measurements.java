package com.atelier.studio.domain;

public class Measurements {
    private double bustCm;
    private double waistCm;
    private double hipCm;
    private double lengthCm;

    public Measurements() {
    }

    public Measurements(double bustCm, double waistCm, double hipCm, double lengthCm) {
        this.bustCm = bustCm;
        this.waistCm = waistCm;
        this.hipCm = hipCm;
        this.lengthCm = lengthCm;
    }

    public double getBustCm() { return bustCm; }
    public void setBustCm(double bustCm) { this.bustCm = bustCm; }
    public double getWaistCm() { return waistCm; }
    public void setWaistCm(double waistCm) { this.waistCm = waistCm; }
    public double getHipCm() { return hipCm; }
    public void setHipCm(double hipCm) { this.hipCm = hipCm; }
    public double getLengthCm() { return lengthCm; }
    public void setLengthCm(double lengthCm) { this.lengthCm = lengthCm; }
}
