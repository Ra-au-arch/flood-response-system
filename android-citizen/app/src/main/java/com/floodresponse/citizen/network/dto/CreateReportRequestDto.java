package com.floodresponse.citizen.network.dto;

public class CreateReportRequestDto {
    private Double latitude;
    private Double longitude;
    private String waterLevel;
    private Integer affectedPeople;
    private String description;
    private String imageUrl;
    private String citizenName;
    private String citizenEmail;
    private String citizenPhone;

    public CreateReportRequestDto(Double latitude, Double longitude, String waterLevel, Integer affectedPeople, String description, String imageUrl, String citizenName, String citizenEmail, String citizenPhone) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.waterLevel = waterLevel;
        this.affectedPeople = affectedPeople;
        this.description = description;
        this.imageUrl = imageUrl;
        this.citizenName = citizenName;
        this.citizenEmail = citizenEmail;
        this.citizenPhone = citizenPhone;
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

    public String getCitizenName() {
        return citizenName;
    }

    public String getCitizenEmail() {
        return citizenEmail;
    }

    public String getCitizenPhone() {
        return citizenPhone;
    }
}
