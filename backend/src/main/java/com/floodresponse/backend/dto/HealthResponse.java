package com.floodresponse.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthResponse {
    private String status;
    private String application;
    private String version;
    private String environment;
    private LocalDateTime timestamp;
    private DatabaseHealth database;
    private Map<String, Object> systemMetrics;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DatabaseHealth {
        private String status;
        private String databaseProduct;
        private long totalReports;
        private long totalUsers;
        private long totalResources;
    }
}
