package com.pawan.agroGuide.model;

import java.util.List;

public class CropResponse {

    private String crop;
    private String tip;
    private Double temperature;
    private int suitabilityScore;
    private List<String> reasons;

    public CropResponse(
            String crop,
            String tip,
            Double temperature,
            int suitabilityScore,
            List<String> reasons) {

        this.crop = crop;
        this.tip = tip;
        this.temperature = temperature;
        this.suitabilityScore = suitabilityScore;
        this.reasons = reasons;
    }

    public String getCrop() {
        return crop;
    }

    public String getTip() {
        return tip;
    }

    public Double getTemperature() {
        return temperature;
    }

    public int getSuitabilityScore() {
        return suitabilityScore;
    }

    public List<String> getReasons() {
        return reasons;
    }
}