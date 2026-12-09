package com.floodresponse.backend.dto;

import com.floodresponse.backend.entity.enums.IncidentStatus;
import com.floodresponse.backend.entity.enums.PriorityLevel;
import com.floodresponse.backend.entity.enums.SusceptibilityLevel;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

public class FloodReportDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        private Long citizenId; // Optional: auto-derived from JWT authentication
        private String citizenName;
        private String citizenEmail;
        private String citizenPhone;

        @NotNull(message = "Latitude is required")
        @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
        @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
        private Double latitude;

        @NotNull(message = "Longitude is required")
        @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
        @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
        private Double longitude;

        @NotBlank(message = "Water level is required")
        private String waterLevel;

        @NotNull(message = "Number of affected people is required")
        @Min(value = 1, message = "Affected people must be at least 1")
        private Integer affectedPeople;

        private String description;
        private String imageUrl;
        private String reportSource; // "MOBILE_APP", "OFFLINE_SMS", etc.
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SmsFallbackRequest {
        private String rawSms;
        private String senderPhone;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusUpdateRequest {
        @NotNull(message = "New incident status is required")
        private IncidentStatus status;
        private String note;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusHistoryResponse {
        private Long id;
        private String oldStatus;
        private String newStatus;
        private String changedBy;
        private String note;
        private LocalDateTime changedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long citizenId;
        private String citizenName;
        private String citizenEmail;
        private String citizenPhone;
        
        // High-precision coordinates (DOUBLE)
        private Double latitude;
        private Double longitude;
        
        private String waterLevel;
        private Integer affectedPeople;
        private String description;
        private String imageUrl;
        private IncidentStatus status;
        private String reportSource;

        // Assessment Info
        private SusceptibilityLevel susceptibilityLevel;
        private Double predictionConfidence;
        private Double priorityScore;
        private PriorityLevel priorityLevel;
        private String priorityExplanation;

        // Dispatched Rescue Team & Fleet Info
        private String assignedTeamName;
        private String assignedTeamMembers;
        private String assignedResourcesSummary;

        private List<StatusHistoryResponse> statusHistories;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
