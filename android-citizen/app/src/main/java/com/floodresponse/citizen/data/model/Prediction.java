package com.floodresponse.citizen.data.model;

import java.io.Serializable;

public class Prediction implements Serializable {
    private SusceptibilityLevel susceptibilityLevel;
    private double confidence;
    private String modelVersion;

    public Prediction() {
    }

    public Prediction(SusceptibilityLevel susceptibilityLevel, double confidence, String modelVersion) {
        this.susceptibilityLevel = susceptibilityLevel;
        this.confidence = confidence;
        this.modelVersion = modelVersion;
    }

    public SusceptibilityLevel getSusceptibilityLevel() {
        return susceptibilityLevel;
    }

    public void setSusceptibilityLevel(SusceptibilityLevel susceptibilityLevel) {
        this.susceptibilityLevel = susceptibilityLevel;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public void setModelVersion(String modelVersion) {
        this.modelVersion = modelVersion;
    }
}
