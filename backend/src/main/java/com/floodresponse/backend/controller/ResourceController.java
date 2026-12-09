package com.floodresponse.backend.controller;

import com.floodresponse.backend.dto.ApiResponse;
import com.floodresponse.backend.dto.ResourceDto;
import com.floodresponse.backend.entity.enums.MemberDutyStatus;
import com.floodresponse.backend.entity.enums.ResourceType;
import com.floodresponse.backend.entity.enums.TeamAvailability;
import com.floodresponse.backend.service.ResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Resource & Team Management", description = "Endpoints for emergency vehicles, rescue teams, personnel duty roster, and live dispatch allocation.")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping("/resources")
    @Operation(summary = "List all emergency resources & vehicles", description = "Returns live inventory levels for Boats, Ambulances, Food Kits, Pumps, Life Jackets, and Medical Teams.")
    public ResponseEntity<ApiResponse<List<ResourceDto.Response>>> getAllResources() {
        List<ResourceDto.Response> resources = resourceService.getAllResources();
        return ResponseEntity.ok(ApiResponse.success("Emergency resources retrieved successfully", resources));
    }

    @PatchMapping("/resources/{id}")
    @Operation(summary = "Update inventory quantity for resource", description = "Updates total or available stock for equipment.")
    public ResponseEntity<ApiResponse<ResourceDto.Response>> updateResource(
            @PathVariable Long id,
            @RequestParam(required = false) Integer totalQuantity,
            @RequestParam(required = false) Integer availableQuantity) {
        ResourceDto.Response updated = resourceService.updateResource(id, totalQuantity, availableQuantity);
        return ResponseEntity.ok(ApiResponse.success("Resource updated successfully", updated));
    }

    @GetMapping("/rescue-teams")
    @Operation(summary = "List all rescue strike teams", description = "Returns roster of NDRF, swiftwater, and medical teams with member roster and live deployment availability.")
    public ResponseEntity<ApiResponse<List<ResourceDto.RescueTeamResponse>>> getAllRescueTeams() {
        List<ResourceDto.RescueTeamResponse> teams = resourceService.getAllRescueTeams();
        return ResponseEntity.ok(ApiResponse.success("Rescue teams retrieved successfully", teams));
    }

    @PostMapping("/rescue-teams")
    @Operation(summary = "Create a new rescue strike team", description = "Registers a new team ready for immediate deployment.")
    public ResponseEntity<ApiResponse<ResourceDto.RescueTeamResponse>> createRescueTeam(
            @Valid @RequestBody ResourceDto.CreateTeamRequest request) {
        ResourceDto.RescueTeamResponse created = resourceService.createRescueTeam(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Rescue team created successfully", created));
    }

    @DeleteMapping("/rescue-teams/{id}")
    @Operation(summary = "Disband rescue strike team", description = "Deletes a rescue team and its member roster.")
    public ResponseEntity<ApiResponse<Void>> deleteRescueTeam(@PathVariable Long id) {
        resourceService.deleteRescueTeam(id);
        return ResponseEntity.ok(ApiResponse.success("Rescue team deleted successfully", null));
    }

    @PostMapping("/rescue-teams/{id}/members")
    @Operation(summary = "Add member to rescue team", description = "Enlists new personnel to a strike team.")
    public ResponseEntity<ApiResponse<ResourceDto.TeamMemberDto>> addTeamMember(
            @PathVariable Long id,
            @Valid @RequestBody ResourceDto.AddMemberRequest request) {
        ResourceDto.TeamMemberDto member = resourceService.addTeamMember(id, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Team member added successfully", member));
    }

    @PatchMapping("/rescue-teams/{teamId}/members/{memberId}/status")
    @Operation(summary = "Update member duty status", description = "Toggles member attendance: PRESENT, ON_DUTY, ABSENT, STANDBY.")
    public ResponseEntity<ApiResponse<ResourceDto.TeamMemberDto>> updateMemberStatus(
            @PathVariable Long teamId,
            @PathVariable Long memberId,
            @RequestParam MemberDutyStatus status) {
        ResourceDto.TeamMemberDto member = resourceService.updateMemberDutyStatus(teamId, memberId, status);
        return ResponseEntity.ok(ApiResponse.success("Member duty status updated successfully", member));
    }

    @DeleteMapping("/rescue-teams/{teamId}/members/{memberId}")
    @Operation(summary = "Remove member from team", description = "Removes personnel from strike team roster.")
    public ResponseEntity<ApiResponse<Void>> deleteMember(
            @PathVariable Long teamId,
            @PathVariable Long memberId) {
        resourceService.deleteTeamMember(teamId, memberId);
        return ResponseEntity.ok(ApiResponse.success("Member removed successfully", null));
    }

    @PatchMapping("/rescue-teams/{id}/status")
    @Operation(summary = "Update rescue team availability status", description = "Updates team status to AVAILABLE, ASSIGNED, DEPLOYED, or STANDBY.")
    public ResponseEntity<ApiResponse<ResourceDto.RescueTeamResponse>> updateTeamStatus(
            @PathVariable Long id,
            @RequestParam TeamAvailability availability) {
        ResourceDto.RescueTeamResponse updated = resourceService.updateTeamAvailability(id, availability);
        return ResponseEntity.ok(ApiResponse.success("Rescue team status updated successfully", updated));
    }

    @PostMapping("/reports/{reportId}/allocate")
    @Operation(summary = "Dispatch rescue units & allocate vehicles", description = "Assigns teams and deducts vehicles/resources for an incident, advancing report lifecycle.")
    public ResponseEntity<ApiResponse<ResourceDto.AllocationResponse>> allocateResources(
            @PathVariable Long reportId,
            @Valid @RequestBody ResourceDto.AllocationRequest request,
            Authentication authentication) {
        String commanderName = (authentication != null) ? authentication.getName() : "Admin Commander";
        ResourceDto.AllocationResponse response = resourceService.allocateResources(reportId, request, commanderName);
        return ResponseEntity.ok(ApiResponse.success("Emergency assets and rescue team dispatched successfully", response));
    }

    @PostMapping("/resources/restock")
    @Operation(summary = "Restock emergency equipment fleet", description = "Adds additional stock to specified resource category.")
    public ResponseEntity<ApiResponse<ResourceDto.Response>> restockResource(
            @RequestParam ResourceType resourceType,
            @RequestParam Integer quantity) {
        ResourceDto.Response updated = resourceService.restockResource(resourceType, quantity);
        return ResponseEntity.ok(ApiResponse.success("Emergency fleet restocked successfully", updated));
    }

    @GetMapping("/reports/{reportId}/allocations")
    @Operation(summary = "Get allocations for incident report", description = "Returns all dispatched resources, vehicles, and teams assigned to this flood report.")
    public ResponseEntity<ApiResponse<List<ResourceDto.AllocationDetail>>> getReportAllocations(@PathVariable Long reportId) {
        List<ResourceDto.AllocationDetail> allocations = resourceService.getReportAllocations(reportId);
        return ResponseEntity.ok(ApiResponse.success("Incident resource allocations retrieved successfully", allocations));
    }

    @DeleteMapping("/reports/{reportId}")
    @Operation(summary = "Delete / archive flood report", description = "Deletes an incident report and automatically recovers any assigned resources.")
    public ResponseEntity<ApiResponse<Void>> deleteReport(@PathVariable Long reportId) {
        resourceService.deleteReport(reportId);
        return ResponseEntity.ok(ApiResponse.success("Flood incident #" + reportId + " deleted successfully", null));
    }
}
