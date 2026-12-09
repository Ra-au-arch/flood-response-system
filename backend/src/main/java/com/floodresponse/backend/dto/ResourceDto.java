package com.floodresponse.backend.dto;

import com.floodresponse.backend.entity.enums.IncidentStatus;
import com.floodresponse.backend.entity.enums.MemberDutyStatus;
import com.floodresponse.backend.entity.enums.ResourceType;
import com.floodresponse.backend.entity.enums.TeamAvailability;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ResourceDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private ResourceType resourceType;
        private Integer totalQuantity;
        private Integer availableQuantity;
        private Integer allocatedQuantity;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeamMemberDto {
        private Long id;
        private String name;
        private String role;
        private MemberDutyStatus dutyStatus;
        private String phone;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateTeamRequest {
        @NotBlank(message = "Team name is required")
        private String teamName;
        private String members;
        private String specialty;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddMemberRequest {
        @NotBlank(message = "Member name is required")
        private String name;
        private String role;
        @Builder.Default
        private MemberDutyStatus dutyStatus = MemberDutyStatus.PRESENT;
        private String phone;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RescueTeamResponse {
        private Long id;
        private String teamName;
        private String members;
        private TeamAvailability availability;
        private Integer totalMemberCount;
        private Integer presentCount;
        @Builder.Default
        private List<TeamMemberDto> memberList = new ArrayList<>();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AllocationItem {
        @NotNull(message = "Resource type is required")
        private ResourceType resourceType;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity allocated must be at least 1")
        private Integer quantity;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AllocationRequest {
        private Long teamId;
        private String teamName;

        @Builder.Default
        private List<AllocationItem> items = new ArrayList<>();

        private String note;
        private IncidentStatus targetStatus;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AllocationDetail {
        private Long id;
        private ResourceType resourceType;
        private Integer quantityAllocated;
        private String allocatedBy;
        private LocalDateTime allocatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AllocationResponse {
        private Long reportId;
        private IncidentStatus newStatus;
        private String assignedTeam;
        private List<AllocationDetail> allocatedResources;
        private String allocatedBy;
        private String auditNote;
        private LocalDateTime allocatedAt;
    }
}
