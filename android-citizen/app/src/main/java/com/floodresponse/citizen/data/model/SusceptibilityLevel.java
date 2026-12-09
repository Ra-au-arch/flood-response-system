package com.floodresponse.citizen.data.model;

public enum SusceptibilityLevel {
    VERY_LOW("Very Low Susceptibility"),
    LOW("Low Susceptibility"),
    MODERATE("Moderate Susceptibility"),
    HIGH("High Susceptibility"),
    VERY_HIGH("Very High Susceptibility");

    private final String displayName;

    SusceptibilityLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
