package com.floodresponse.backend.controller;

import com.floodresponse.backend.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@Tag(name = "System Root", description = "Root information and entry points")
public class RootController {

    @GetMapping("/")
    @Operation(summary = "System Overview & Entry Points", description = "Provides root API information, versioning, and documentation links.")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRoot() {
        Map<String, Object> info = new HashMap<>();
        info.put("service", "Flood Disaster Response & Decision Support Backend");
        info.put("version", "1.0.0 (Week 1 Foundation)");
        info.put("swaggerUI", "/swagger-ui.html");
        info.put("apiDocs", "/v3/api-docs");
        info.put("healthCheck", "/api/v1/health");
        info.put("status", "ACTIVE");
        info.put("nextMilestone", "Week 2 - Citizen Auth & Real Flood Reporting APIs");

        return ResponseEntity.ok(ApiResponse.ok(info, "Flood Response System Backend is operational"));
    }
}
