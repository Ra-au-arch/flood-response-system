package com.floodresponse.backend.controller;

import com.floodresponse.backend.dto.AnalyticsDto;
import com.floodresponse.backend.dto.ApiResponse;
import com.floodresponse.backend.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "Command Center Analytics", description = "Endpoints for real-time situational awareness, KPI summary metrics, and spatial disaster analytics.")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Real-time command center summary KPIs", description = "Returns active incident counts, critical alerts, casualties trapped, and fleet readiness.")
    public ResponseEntity<ApiResponse<AnalyticsDto.SummaryResponse>> getSummaryMetrics() {
        AnalyticsDto.SummaryResponse summary = analyticsService.getSummaryMetrics();
        return ResponseEntity.ok(ApiResponse.success("Command analytics summary retrieved successfully", summary));
    }

    @GetMapping("/susceptibility-distribution")
    @Operation(summary = "AI Flood susceptibility distribution", description = "Returns count of incidents categorized across VERY_HIGH, HIGH, MODERATE, and LOW susceptibility zones.")
    public ResponseEntity<ApiResponse<AnalyticsDto.DistributionResponse>> getSusceptibilityDistribution() {
        AnalyticsDto.DistributionResponse distribution = analyticsService.getSusceptibilityDistribution();
        return ResponseEntity.ok(ApiResponse.success("Susceptibility distribution retrieved successfully", distribution));
    }

    @GetMapping("/priority-distribution")
    @Operation(summary = "Incident priority triage distribution", description = "Returns count of incidents categorized across CRITICAL, HIGH, MEDIUM, and LOW priority tiers.")
    public ResponseEntity<ApiResponse<AnalyticsDto.DistributionResponse>> getPriorityDistribution() {
        AnalyticsDto.DistributionResponse distribution = analyticsService.getPriorityDistribution();
        return ResponseEntity.ok(ApiResponse.success("Priority distribution retrieved successfully", distribution));
    }
}
