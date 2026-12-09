package com.floodresponse.backend.service;

import com.floodresponse.backend.dto.ResourceDto;
import com.floodresponse.backend.entity.*;
import com.floodresponse.backend.entity.enums.IncidentStatus;
import com.floodresponse.backend.entity.enums.MemberDutyStatus;
import com.floodresponse.backend.entity.enums.ResourceType;
import com.floodresponse.backend.entity.enums.TeamAvailability;
import com.floodresponse.backend.exception.ApiException;
import com.floodresponse.backend.exception.ResourceNotFoundException;
import com.floodresponse.backend.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final RescueTeamRepository rescueTeamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final ResourceAllocationRepository allocationRepository;
    private final FloodReportRepository reportRepository;
    private final IncidentStatusHistoryRepository statusHistoryRepository;
    private final PredictionRepository predictionRepository;
    private final IncidentPriorityRepository priorityRepository;
    private final EnvironmentalDataRepository environmentalDataRepository;
    private final ImageAttachmentRepository imageAttachmentRepository;

    public ResourceService(
            ResourceRepository resourceRepository,
            RescueTeamRepository rescueTeamRepository,
            TeamMemberRepository teamMemberRepository,
            ResourceAllocationRepository allocationRepository,
            FloodReportRepository reportRepository,
            IncidentStatusHistoryRepository statusHistoryRepository,
            PredictionRepository predictionRepository,
            IncidentPriorityRepository priorityRepository,
            EnvironmentalDataRepository environmentalDataRepository,
            ImageAttachmentRepository imageAttachmentRepository) {
        this.resourceRepository = resourceRepository;
        this.rescueTeamRepository = rescueTeamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.allocationRepository = allocationRepository;
        this.reportRepository = reportRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.predictionRepository = predictionRepository;
        this.priorityRepository = priorityRepository;
        this.environmentalDataRepository = environmentalDataRepository;
        this.imageAttachmentRepository = imageAttachmentRepository;
    }

    @Transactional(readOnly = true)
    public List<ResourceDto.Response> getAllResources() {
        return resourceRepository.findAll().stream()
                .map(this::mapResourceToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ResourceDto.Response updateResource(Long id, Integer totalQuantity, Integer availableQuantity) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));

        if (totalQuantity != null) {
            resource.setTotalQuantity(Math.max(0, totalQuantity));
        }
        if (availableQuantity != null) {
            if (availableQuantity > resource.getTotalQuantity()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Available quantity cannot exceed total quantity.");
            }
            resource.setAvailableQuantity(Math.max(0, availableQuantity));
        }

        Resource updated = resourceRepository.save(resource);
        return mapResourceToDto(updated);
    }

    @Transactional
    public ResourceDto.Response restockResource(ResourceType resourceType, Integer addQuantity) {
        if (addQuantity == null || addQuantity <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Restock quantity must be greater than 0");
        }
        Resource resource = resourceRepository.findByResourceType(resourceType)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found for type: " + resourceType));

        resource.setTotalQuantity(resource.getTotalQuantity() + addQuantity);
        resource.setAvailableQuantity(resource.getAvailableQuantity() + addQuantity);
        Resource saved = resourceRepository.save(resource);
        log.info("Restocked {} by +{} units (New Total: {}, Avail: {})", resourceType, addQuantity, saved.getTotalQuantity(), saved.getAvailableQuantity());
        return mapResourceToDto(saved);
    }

    @Transactional
    public List<ResourceDto.RescueTeamResponse> getAllRescueTeams() {
        List<RescueTeam> teams = rescueTeamRepository.findAll();
        List<ResourceDto.RescueTeamResponse> response = new ArrayList<>();

        for (RescueTeam t : teams) {
            ensureTeamMembersPopulated(t);
            response.add(mapTeamToDto(t));
        }
        return response;
    }

    private void ensureTeamMembersPopulated(RescueTeam team) {
        List<TeamMember> members = teamMemberRepository.findByTeamId(team.getId());
        if (members.isEmpty() && team.getMembers() != null && !team.getMembers().trim().isEmpty()) {
            String[] names = team.getMembers().split(",");
            for (String rawName : names) {
                String name = rawName.trim();
                if (name.isEmpty()) continue;
                String role = "Rescue Specialist";
                if (name.contains("Capt.") || name.contains("Insp.") || name.contains("Commander")) {
                    role = "Strike Commander";
                } else if (name.contains("Dr.") || name.contains("Medic") || name.contains("Nurse")) {
                    role = "Trauma Paramedic";
                } else if (name.contains("Diver") || name.contains("Torres")) {
                    role = "Swiftwater Diver";
                } else if (name.contains("Operator") || name.contains("Drone")) {
                    role = "Drone Pilot & Recon";
                }

                TeamMember tm = TeamMember.builder()
                        .team(team)
                        .name(name)
                        .role(role)
                        .dutyStatus(MemberDutyStatus.PRESENT)
                        .phone("+91-9840" + (10000 + (int)(Math.random() * 89999)))
                        .build();
                teamMemberRepository.save(tm);
            }
        }
    }

    @Transactional
    public ResourceDto.RescueTeamResponse createRescueTeam(ResourceDto.CreateTeamRequest request) {
        if (rescueTeamRepository.existsByTeamName(request.getTeamName())) {
            throw new ApiException(HttpStatus.CONFLICT, "Rescue team with name '" + request.getTeamName() + "' already exists.");
        }

        RescueTeam team = RescueTeam.builder()
                .teamName(request.getTeamName())
                .members(request.getMembers() != null ? request.getMembers() : "")
                .availability(TeamAvailability.AVAILABLE)
                .build();
        RescueTeam saved = rescueTeamRepository.save(team);

        // Populate initial members if provided
        if (request.getMembers() != null && !request.getMembers().trim().isEmpty()) {
            String[] names = request.getMembers().split(",");
            for (String n : names) {
                String memberName = n.trim();
                if (!memberName.isEmpty()) {
                    TeamMember member = TeamMember.builder()
                            .team(saved)
                            .name(memberName)
                            .role(request.getSpecialty() != null ? request.getSpecialty() : "Rescue Specialist")
                            .dutyStatus(MemberDutyStatus.PRESENT)
                            .phone("+91-9840" + (10000 + (int)(Math.random() * 89999)))
                            .build();
                    teamMemberRepository.save(member);
                }
            }
        }

        log.info("Created new rescue strike team: {}", saved.getTeamName());
        return mapTeamToDto(saved);
    }

    @Transactional
    public ResourceDto.TeamMemberDto addTeamMember(Long teamId, ResourceDto.AddMemberRequest request) {
        RescueTeam team = rescueTeamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue team not found with id: " + teamId));

        TeamMember member = TeamMember.builder()
                .team(team)
                .name(request.getName().trim())
                .role(request.getRole() != null ? request.getRole().trim() : "Rescue Specialist")
                .dutyStatus(request.getDutyStatus() != null ? request.getDutyStatus() : MemberDutyStatus.PRESENT)
                .phone(request.getPhone() != null ? request.getPhone().trim() : "+91-9876543210")
                .build();

        TeamMember saved = teamMemberRepository.save(member);
        updateTeamMembersSummaryString(team);
        log.info("Added personnel {} to team {}", saved.getName(), team.getTeamName());

        return mapMemberToDto(saved);
    }

    @Transactional
    public ResourceDto.TeamMemberDto updateMemberDutyStatus(Long teamId, Long memberId, MemberDutyStatus status) {
        TeamMember member = teamMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Team member not found with id: " + memberId));

        member.setDutyStatus(status);
        TeamMember saved = teamMemberRepository.save(member);
        log.info("Updated duty status of {} to {}", saved.getName(), status);
        return mapMemberToDto(saved);
    }

    @Transactional
    public void deleteTeamMember(Long teamId, Long memberId) {
        TeamMember member = teamMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Team member not found with id: " + memberId));
        RescueTeam team = member.getTeam();
        teamMemberRepository.delete(member);
        if (team != null) {
            updateTeamMembersSummaryString(team);
        }
        log.info("Deleted member #{} from team", memberId);
    }

    @Transactional
    public void deleteRescueTeam(Long teamId) {
        RescueTeam team = rescueTeamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue team not found with id: " + teamId));

        teamMemberRepository.deleteByTeamId(teamId);
        rescueTeamRepository.delete(team);
        log.info("Disbanded rescue team #{}", teamId);
    }

    private void updateTeamMembersSummaryString(RescueTeam team) {
        List<TeamMember> list = teamMemberRepository.findByTeamId(team.getId());
        String summary = list.stream().map(TeamMember::getName).collect(Collectors.joining(", "));
        team.setMembers(summary);
        rescueTeamRepository.save(team);
    }

    @Transactional
    public ResourceDto.RescueTeamResponse updateTeamAvailability(Long id, TeamAvailability availability) {
        RescueTeam team = rescueTeamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rescue team not found with id: " + id));
        team.setAvailability(availability);
        RescueTeam saved = rescueTeamRepository.save(team);
        return mapTeamToDto(saved);
    }

    @Transactional
    public ResourceDto.AllocationResponse allocateResources(Long reportId, ResourceDto.AllocationRequest request, String allocatedBy) {
        FloodReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Flood report not found with id: " + reportId));

        String commanderName = (allocatedBy != null && !allocatedBy.trim().isEmpty()) ? allocatedBy : "Admin Commander";
        StringBuilder auditNoteBuilder = new StringBuilder();
        String assignedTeamName = null;

        IncidentStatus oldStatus = report.getStatus();
        IncidentStatus newStatus = (request.getTargetStatus() != null) ? request.getTargetStatus() : IncidentStatus.ASSIGNED;
        boolean isMissionComplete = (newStatus == IncidentStatus.COMPLETED || newStatus == IncidentStatus.RESOLVED);

        // 1. Assign Rescue Team if provided
        if (request.getTeamId() != null) {
            RescueTeam team = rescueTeamRepository.findById(request.getTeamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Rescue team not found with id: " + request.getTeamId()));
            
            // If mission is completed, make team available again; otherwise mark ASSIGNED
            team.setAvailability(isMissionComplete ? TeamAvailability.AVAILABLE : TeamAvailability.ASSIGNED);
            rescueTeamRepository.save(team);
            assignedTeamName = team.getTeamName();
            auditNoteBuilder.append("Assigned Unit: ").append(assignedTeamName).append(". ");
        } else if (request.getTeamName() != null && !request.getTeamName().trim().isEmpty()) {
            assignedTeamName = request.getTeamName();
            auditNoteBuilder.append("Assigned Unit: ").append(assignedTeamName).append(". ");
        }

        // 2. Allocate and decrement specific vehicles/resources (Boats, Ambulances, Food Kits, etc.)
        List<ResourceDto.AllocationDetail> savedAllocations = new ArrayList<>();
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            auditNoteBuilder.append("Dispatched Assets: ");
            for (ResourceDto.AllocationItem item : request.getItems()) {
                if (item.getQuantity() == null || item.getQuantity() <= 0) continue;

                Resource resource = resourceRepository.findByResourceType(item.getResourceType())
                        .orElseThrow(() -> new ResourceNotFoundException("Resource inventory not found for type: " + item.getResourceType()));

                if (!isMissionComplete) {
                    if (resource.getAvailableQuantity() < item.getQuantity()) {
                        throw new ApiException(
                                HttpStatus.CONFLICT,
                                String.format("Insufficient inventory for %s: Requested %d units, but only %d units available.",
                                        item.getResourceType().name(), item.getQuantity(), resource.getAvailableQuantity())
                        );
                    }
                    resource.setAvailableQuantity(resource.getAvailableQuantity() - item.getQuantity());
                    resourceRepository.save(resource);
                }

                ResourceAllocation allocation = ResourceAllocation.builder()
                        .report(report)
                        .resource(resource)
                        .quantityAllocated(item.getQuantity())
                        .allocatedBy(commanderName)
                        .build();

                ResourceAllocation saved = allocationRepository.save(allocation);

                savedAllocations.add(ResourceDto.AllocationDetail.builder()
                        .id(saved.getId())
                        .resourceType(resource.getResourceType())
                        .quantityAllocated(saved.getQuantityAllocated())
                        .allocatedBy(saved.getAllocatedBy())
                        .allocatedAt(saved.getAllocatedAt())
                        .build());

                auditNoteBuilder.append(item.getQuantity()).append("x ").append(item.getResourceType().name()).append(", ");
            }
        }

        // If completing mission, recover all allocated equipment and release all assigned teams
        if (isMissionComplete) {
            recoverAllocatedResources(reportId);
            releaseAssignedTeamsForReport(reportId);
            auditNoteBuilder.append("Mission completed. Rescue teams and vehicles returned to active fleet.");
        }

        // 3. Status Transition
        report.setStatus(newStatus);
        reportRepository.save(report);

        // 4. Record Status History Audit Log
        String customNote = (request.getNote() != null && !request.getNote().trim().isEmpty())
                ? request.getNote()
                : auditNoteBuilder.toString().trim();

        if (customNote.isEmpty()) {
            customNote = isMissionComplete 
                ? "Mission completed successfully. Citizens evacuated and relocated." 
                : "Resources and emergency units allocated to incident.";
        }

        IncidentStatusHistory history = IncidentStatusHistory.builder()
                .report(report)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .changedBy(commanderName)
                .note(customNote)
                .build();
        statusHistoryRepository.save(history);

        log.info("Dispatched resources for Report #{}: {} -> {} by {}", reportId, oldStatus, newStatus, commanderName);

        return ResourceDto.AllocationResponse.builder()
                .reportId(reportId)
                .newStatus(newStatus)
                .assignedTeam(assignedTeamName)
                .allocatedResources(savedAllocations)
                .allocatedBy(commanderName)
                .auditNote(customNote)
                .allocatedAt(LocalDateTime.now())
                .build();
    }

    private void releaseAssignedTeamsForReport(Long reportId) {
        try {
            List<IncidentStatusHistory> histories = statusHistoryRepository.findByReportIdOrderByChangedAtDesc(reportId);
            for (IncidentStatusHistory h : histories) {
                if (h.getNote() != null && h.getNote().contains("Assigned Unit: ")) {
                    String note = h.getNote();
                    int start = note.indexOf("Assigned Unit: ") + 15;
                    int end = note.indexOf(".", start);
                    if (end > start) {
                        String teamName = note.substring(start, end).trim();
                        rescueTeamRepository.findAll().stream()
                                .filter(t -> t.getTeamName().equalsIgnoreCase(teamName))
                                .findFirst()
                                .ifPresent(t -> {
                                    t.setAvailability(TeamAvailability.AVAILABLE);
                                    rescueTeamRepository.save(t);
                                    log.info("Released strike unit '{}' back to READY FOR DISPATCH on completion of Report #{}", t.getTeamName(), reportId);
                                });
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Notice: team auto-release encountered: {}", e.getMessage());
        }
    }

    private void recoverAllocatedResources(Long reportId) {
        List<ResourceAllocation> allocations = allocationRepository.findByReportId(reportId);
        for (ResourceAllocation alloc : allocations) {
            Resource res = alloc.getResource();
            if (res != null) {
                int newAvail = Math.min(res.getTotalQuantity(), res.getAvailableQuantity() + alloc.getQuantityAllocated());
                res.setAvailableQuantity(newAvail);
                resourceRepository.save(res);
            }
        }
    }

    @Transactional
    public void deleteReport(Long reportId) {
        FloodReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Flood report not found with id: " + reportId));

        recoverAllocatedResources(reportId);
        releaseAssignedTeamsForReport(reportId);

        allocationRepository.deleteByReportId(reportId);
        statusHistoryRepository.deleteByReportId(reportId);
        predictionRepository.deleteByReportId(reportId);
        priorityRepository.deleteByReportId(reportId);
        environmentalDataRepository.deleteByReportId(reportId);
        imageAttachmentRepository.deleteByReportId(reportId);

        reportRepository.delete(report);
        log.info("Deleted Flood Report #{} and recovered associated assets.", reportId);
    }

    @Transactional(readOnly = true)
    public List<ResourceDto.AllocationDetail> getReportAllocations(Long reportId) {
        return allocationRepository.findByReportId(reportId).stream()
                .map(a -> ResourceDto.AllocationDetail.builder()
                        .id(a.getId())
                        .resourceType(a.getResource().getResourceType())
                        .quantityAllocated(a.getQuantityAllocated())
                        .allocatedBy(a.getAllocatedBy())
                        .allocatedAt(a.getAllocatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    private ResourceDto.RescueTeamResponse mapTeamToDto(RescueTeam team) {
        List<TeamMember> members = teamMemberRepository.findByTeamId(team.getId());
        List<ResourceDto.TeamMemberDto> memberDtos = members.stream()
                .map(this::mapMemberToDto)
                .collect(Collectors.toList());

        long present = members.stream().filter(m -> m.getDutyStatus() == MemberDutyStatus.PRESENT || m.getDutyStatus() == MemberDutyStatus.ON_DUTY).count();

        return ResourceDto.RescueTeamResponse.builder()
                .id(team.getId())
                .teamName(team.getTeamName())
                .members(team.getMembers())
                .availability(team.getAvailability())
                .totalMemberCount(members.size())
                .presentCount((int) present)
                .memberList(memberDtos)
                .build();
    }

    private ResourceDto.TeamMemberDto mapMemberToDto(TeamMember tm) {
        return ResourceDto.TeamMemberDto.builder()
                .id(tm.getId())
                .name(tm.getName())
                .role(tm.getRole())
                .dutyStatus(tm.getDutyStatus())
                .phone(tm.getPhone())
                .build();
    }

    private ResourceDto.Response mapResourceToDto(Resource resource) {
        int total = resource.getTotalQuantity() != null ? resource.getTotalQuantity() : 0;
        int available = resource.getAvailableQuantity() != null ? resource.getAvailableQuantity() : 0;
        int allocated = Math.max(0, total - available);

        return ResourceDto.Response.builder()
                .id(resource.getId())
                .resourceType(resource.getResourceType())
                .totalQuantity(total)
                .availableQuantity(available)
                .allocatedQuantity(allocated)
                .build();
    }
}
