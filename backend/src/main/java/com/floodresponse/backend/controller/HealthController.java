package com.floodresponse.backend.controller;

import com.floodresponse.backend.dto.ApiResponse;
import com.floodresponse.backend.dto.HealthResponse;
import com.floodresponse.backend.service.HealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "System Health", description = "Endpoints for backend runtime status and database diagnostics")
public class HealthController {

    private final HealthService healthService;

    @GetMapping("/health")
    @Operation(summary = "Get System Health & Database Diagnostics", description = "Checks system uptime, database connection, record statistics, and hardware runtime specs.")
    public ResponseEntity<ApiResponse<HealthResponse>> getHealth() {
        HealthResponse health = healthService.getSystemHealth();
        return ResponseEntity.ok(ApiResponse.ok(health, "System health status retrieved successfully"));
    }
}
