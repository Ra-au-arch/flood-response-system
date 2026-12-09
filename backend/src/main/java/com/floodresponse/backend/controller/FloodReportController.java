package com.floodresponse.backend.controller;

import com.floodresponse.backend.dto.ApiResponse;
import com.floodresponse.backend.dto.FloodReportDto;
import com.floodresponse.backend.entity.enums.IncidentStatus;
import com.floodresponse.backend.service.FileStorageService;
import com.floodresponse.backend.service.FloodReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@Tag(name = "Flood Reports", description = "Citizen flood incident reporting, photo attachments, and status tracking")
public class FloodReportController {

    private final FloodReportService reportService;
    private final FileStorageService fileStorageService;

    public FloodReportController(FloodReportService reportService, FileStorageService fileStorageService) {
        this.reportService = reportService;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Submit new flood distress report (JSON)", description = "Creates a new flood report in PENDING status")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<FloodReportDto.Response>> createReportJson(
            @Valid @RequestBody FloodReportDto.CreateRequest request,
            Authentication authentication) {
        String citizenEmail = authentication != null ? authentication.getName() : null;
        FloodReportDto.Response response = reportService.createReport(request, citizenEmail, null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Flood distress report submitted successfully", response));
    }

    @PostMapping(value = "/submit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Submit flood distress report with photo evidence (Multipart)", description = "Submits report data along with optional image upload")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<FloodReportDto.Response>> createReportMultipart(
            @RequestPart("report") @Valid FloodReportDto.CreateRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Authentication authentication) {
        String citizenEmail = authentication != null ? authentication.getName() : null;
        FloodReportDto.Response response = reportService.createReport(request, citizenEmail, image);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Flood report with photographic evidence submitted successfully", response));
    }

    @PostMapping(value = "/sms-fallback", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Ingest Offline SMS Distress Telemetry", description = "Decodes compressed emergency SMS packet (FLDRPT#LAT,LON#WATER#PEOPLE#PHONE#DESC) into a live flood incident")
    public ResponseEntity<ApiResponse<FloodReportDto.Response>> ingestSmsReport(
            @RequestBody FloodReportDto.SmsFallbackRequest request) {
        FloodReportDto.Response response = reportService.ingestSmsReport(request.getRawSms(), request.getSenderPhone());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Emergency SMS distress report decoded and ingested successfully", response));
    }

    @GetMapping("/my-reports")
    @Operation(summary = "Get current citizen's submitted reports", description = "Retrieves all reports submitted by the logged-in citizen sorted by newest first")
    public ResponseEntity<ApiResponse<List<FloodReportDto.Response>>> getMyReports(
            @RequestParam(required = false) String email,
            Authentication authentication) {
        String citizenEmail = (authentication != null && authentication.isAuthenticated() && !authentication.getName().equals("anonymousUser"))
                ? authentication.getName()
                : email;
        List<FloodReportDto.Response> response = reportService.getMyReports(citizenEmail);
        return ResponseEntity.ok(ApiResponse.success("User reports retrieved successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get flood incident details by ID", description = "Retrieves complete incident details including location, assessment, and lifecycle timeline")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<FloodReportDto.Response>> getReportById(@PathVariable Long id) {
        FloodReportDto.Response response = reportService.getReportById(id);
        return ResponseEntity.ok(ApiResponse.success("Report details retrieved successfully", response));
    }

    @GetMapping
    @Operation(summary = "List all reports (Admin/Responder)", description = "Returns all incident reports, optionally filtered by status")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<List<FloodReportDto.Response>>> getAllReports(
            @RequestParam(required = false) IncidentStatus status) {
        List<FloodReportDto.Response> response = reportService.getAllReports(status);
        return ResponseEntity.ok(ApiResponse.success("Incident reports retrieved successfully", response));
    }

    @GetMapping("/public")
    @Operation(summary = "Public active incident feed", description = "Returns recent publicly visible flood alerts for home screens and warnings")
    public ResponseEntity<ApiResponse<List<FloodReportDto.Response>>> getPublicReports() {
        List<FloodReportDto.Response> response = reportService.getPublicReports();
        return ResponseEntity.ok(ApiResponse.success("Public reports retrieved successfully", response));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update report status (Admin only)", description = "Transitions an incident status (ASSIGNED, IN_PROGRESS, COMPLETED)")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponse<FloodReportDto.Response>> updateReportStatus(
            @PathVariable Long id,
            @Valid @RequestBody FloodReportDto.StatusUpdateRequest request,
            Authentication authentication) {
        String adminEmail = authentication != null ? authentication.getName() : "ADMIN";
        FloodReportDto.Response response = reportService.updateReportStatus(id, request, adminEmail);
        return ResponseEntity.ok(ApiResponse.success("Report status updated successfully", response));
    }

    @GetMapping("/images/{fileName:.+}")
    @Operation(summary = "View/Download uploaded flood incident image", description = "Serves stored photographic evidence files")
    public ResponseEntity<Resource> getImageFile(@PathVariable String fileName, HttpServletRequest request) {
        Resource resource = fileStorageService.loadFileAsResource(fileName);

        String contentType = null;
        try {
            contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
        } catch (IOException ignored) {}

        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
