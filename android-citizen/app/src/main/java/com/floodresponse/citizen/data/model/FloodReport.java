package com.floodresponse.citizen.data.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class FloodReport implements Serializable {
    private Long id;
    private Long citizenId;
    private String citizenEmail;
    private String citizenName;
    
    private IncidentLocation location;
    private String waterLevel;
    private int affectedPeople;
    private String description;
    
    // Real local photo attachment details
    private String localImagePath;
    private String localImageFileName;
    private String imageUrl;
    
    private IncidentStatus status;
    private String formattedDate;

    // AI ML Susceptibility Assessment
    private String susceptibilityLevel;
    private Double predictionConfidence;

    // Priority Assessment & Decision Support
    private PriorityLevel initialPriorityLevel;
    private double initialPriorityScore;
    private String initialAssessmentExplanation;
    private List<Resource> initialRecommendedResources = new ArrayList<>();

    public FloodReport() {
    }

    public FloodReport(Long id, Long citizenId, String citizenEmail, String citizenName,
                       IncidentLocation location, String waterLevel, int affectedPeople,
                       String description, String localImagePath, String localImageFileName,
                       IncidentStatus status, String formattedDate) {
        this.id = id;
        this.citizenId = citizenId;
        this.citizenEmail = citizenEmail;
        this.citizenName = citizenName;
        this.location = location;
        this.waterLevel = waterLevel;
        this.affectedPeople = affectedPeople;
        this.description = description;
        this.localImagePath = localImagePath;
        this.localImageFileName = localImageFileName;
        this.status = status;
        this.formattedDate = formattedDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCitizenId() {
        return citizenId;
    }

    public void setCitizenId(Long citizenId) {
        this.citizenId = citizenId;
    }

    public String getCitizenEmail() {
        return citizenEmail;
    }

    public void setCitizenEmail(String citizenEmail) {
        this.citizenEmail = citizenEmail;
    }

    public String getCitizenName() {
        return citizenName;
    }

    public void setCitizenName(String citizenName) {
        this.citizenName = citizenName;
    }

    public IncidentLocation getLocation() {
        return location;
    }

    public void setLocation(IncidentLocation location) {
        this.location = location;
    }

    public double getLatitude() {
        return location != null ? location.getLatitude() : 0.0;
    }

    public double getLongitude() {
        return location != null ? location.getLongitude() : 0.0;
    }

    public String getWaterLevel() {
        return waterLevel;
    }

    public void setWaterLevel(String waterLevel) {
        this.waterLevel = waterLevel;
    }

    public int getAffectedPeople() {
        return affectedPeople;
    }

    public void setAffectedPeople(int affectedPeople) {
        this.affectedPeople = affectedPeople;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocalImagePath() {
        return localImagePath;
    }

    public void setLocalImagePath(String localImagePath) {
        this.localImagePath = localImagePath;
    }

    public String getImageUrl() {
        return imageUrl != null ? imageUrl : localImagePath;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getLocalImageFileName() {
        return localImageFileName;
    }

    public void setLocalImageFileName(String localImageFileName) {
        this.localImageFileName = localImageFileName;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }

    public String getFormattedDate() {
        return formattedDate;
    }

    public void setFormattedDate(String formattedDate) {
        this.formattedDate = formattedDate;
    }

    public String getSusceptibilityLevel() {
        return susceptibilityLevel;
    }

    public void setSusceptibilityLevel(String susceptibilityLevel) {
        this.susceptibilityLevel = susceptibilityLevel;
    }

    public Double getPredictionConfidence() {
        return predictionConfidence;
    }

    public void setPredictionConfidence(Double predictionConfidence) {
        this.predictionConfidence = predictionConfidence;
    }

    public PriorityLevel getInitialPriorityLevel() {
        return initialPriorityLevel;
    }

    public void setInitialPriorityLevel(PriorityLevel initialPriorityLevel) {
        this.initialPriorityLevel = initialPriorityLevel;
    }

    public double getInitialPriorityScore() {
        return initialPriorityScore;
    }

    public void setInitialPriorityScore(double initialPriorityScore) {
        this.initialPriorityScore = initialPriorityScore;
    }

    public String getInitialAssessmentExplanation() {
        return initialAssessmentExplanation;
    }

    public void setInitialAssessmentExplanation(String initialAssessmentExplanation) {
        this.initialAssessmentExplanation = initialAssessmentExplanation;
    }

    public List<Resource> getInitialRecommendedResources() {
        return initialRecommendedResources;
    }

    public void setInitialRecommendedResources(List<Resource> initialRecommendedResources) {
        this.initialRecommendedResources = initialRecommendedResources;
    }

    // Dispatched Team & Fleet Info
    private String assignedTeamName;
    private String assignedTeamMembers;
    private String assignedResourcesSummary;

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
}
