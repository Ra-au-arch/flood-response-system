package com.floodresponse.citizen.data.model;

import java.io.Serializable;

public class IncidentPriority implements Serializable {
    private double priorityScore;
    private PriorityLevel priorityLevel;
    private String explanation;

    public IncidentPriority() {
    }

    public IncidentPriority(double priorityScore, PriorityLevel priorityLevel, String explanation) {
        this.priorityScore = priorityScore;
        this.priorityLevel = priorityLevel;
        this.explanation = explanation;
    }

    public double getPriorityScore() {
        return priorityScore;
    }

    public void setPriorityScore(double priorityScore) {
        this.priorityScore = priorityScore;
    }

    public PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    public void setPriorityLevel(PriorityLevel priorityLevel) {
        this.priorityLevel = priorityLevel;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}
