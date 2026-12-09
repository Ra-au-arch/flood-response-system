package com.floodresponse.citizen.network.dto;

import java.util.List;

public class FloodReportResponseDto {
    private Long id;
    private Long citizenId;
    private String citizenName;
    private String citizenEmail;
    private String citizenPhone;
    private Double latitude;
    private Double longitude;
    private String waterLevel;
    private Integer affectedPeople;
    private String description;
    private String imageUrl;
    private String status;
    private String susceptibilityLevel;
    private Double predictionConfidence;
    private String priorityLevel;
    private Double priorityScore;
    private String priorityExplanation;

    // Dispatched Team & Fleet fields
    private String assignedTeamName;
    private String assignedTeamMembers;
    private String assignedResourcesSummary;

    private String createdAt;
    private String updatedAt;

    public Long getId() {
        return id;
    }

    public Long getCitizenId() {
        return citizenId;
    }

    public String getCitizenName() {
        return citizenName;
    }

    public String getCitizenEmail() {
        return citizenEmail;
    }

    public String getCitizenPhone() {
        return citizenPhone;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getWaterLevel() {
        return waterLevel;
    }

    public Integer getAffectedPeople() {
        return affectedPeople;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getStatus() {
        return status;
    }

    public String getSusceptibilityLevel() {
        return susceptibilityLevel;
    }

    public Double getPredictionConfidence() {
        return predictionConfidence;
    }

    public String getPriorityLevel() {
        return priorityLevel;
    }

    public Double getPriorityScore() {
        return priorityScore;
    }

    public String getPriorityExplanation() {
        return priorityExplanation;
    }

    public String getAssignedTeamName() {
        return assignedTeamName;
    }

    public void setAssignedTeamName(String assignedTeamName) {
        this.assignedTeamName = assignedTeamName;
    }

    public String getAssignedTeamMembers() {
        return assignedTeamMembers;
    }

    public void setAssignedTeamMembers(String assignedTeamMembers) {
        this.assignedTeamMembers = assignedTeamMembers;
    }

    public String getAssignedResourcesSummary() {
        return assignedResourcesSummary;
    }

    public void setAssignedResourcesSummary(String assignedResourcesSummary) {
        this.assignedResourcesSummary = assignedResourcesSummary;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
