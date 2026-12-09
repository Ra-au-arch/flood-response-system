package com.floodresponse.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

public class AnalyticsDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryResponse {
        private long totalReports;
        private long pendingReports;
        private long assignedReports;
        private long inProgressReports;
        private long resolvedReports;

        private long criticalPriorityReports;
        private long highPriorityReports;
        private long mediumPriorityReports;
        private long lowPriorityReports;

        private long totalCasualtiesAffected;

        private int totalBoats;
        private int availableBoats;
        private int totalAmbulances;
        private int availableAmbulances;
        private int totalRescueTeams;
        private int availableRescueTeams;
        private int totalFoodKits;
        private int availableFoodKits;

        private double responseReadinessScore;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DistributionResponse {
        private String category;
        private Map<String, Long> counts;
    }
}
