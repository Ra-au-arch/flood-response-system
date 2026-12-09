package com.floodresponse.backend.service;

import com.floodresponse.backend.dto.FloodReportDto;
import com.floodresponse.backend.entity.*;
import com.floodresponse.backend.entity.enums.IncidentStatus;
import com.floodresponse.backend.entity.enums.PriorityLevel;
import com.floodresponse.backend.entity.enums.Role;
import com.floodresponse.backend.entity.enums.SusceptibilityLevel;
import com.floodresponse.backend.exception.ApiException;
import com.floodresponse.backend.exception.ResourceNotFoundException;
import com.floodresponse.backend.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FloodReportService {

    private final FloodReportRepository reportRepository;
    private final UserRepository userRepository;
    private final IncidentPriorityRepository priorityRepository;
    private final IncidentStatusHistoryRepository statusHistoryRepository;
    private final ImageAttachmentRepository imageAttachmentRepository;
    private final FileStorageService fileStorageService;
    private final PredictionService predictionService;

    public FloodReportService(FloodReportRepository reportRepository,
                              UserRepository userRepository,
                              IncidentPriorityRepository priorityRepository,
                              IncidentStatusHistoryRepository statusHistoryRepository,
                              ImageAttachmentRepository imageAttachmentRepository,
                              FileStorageService fileStorageService,
                              PredictionService predictionService) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.priorityRepository = priorityRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.imageAttachmentRepository = imageAttachmentRepository;
        this.fileStorageService = fileStorageService;
        this.predictionService = predictionService;
    }

    @Transactional
    public FloodReportDto.Response createReport(FloodReportDto.CreateRequest request,
                                                String citizenEmail,
                                                MultipartFile image) {
        User citizen = null;
        String effectiveEmail = (citizenEmail != null && !citizenEmail.trim().isEmpty())
                ? citizenEmail
                : request.getCitizenEmail();

        if (effectiveEmail != null && !effectiveEmail.trim().isEmpty()) {
            citizen = userRepository.findByEmail(effectiveEmail)
                    .orElseGet(() -> {
                        String name = (request.getCitizenName() != null && !request.getCitizenName().trim().isEmpty())
                                ? request.getCitizenName()
                                : "Citizen";
                        String phone = (request.getCitizenPhone() != null && !request.getCitizenPhone().trim().isEmpty())
                                ? request.getCitizenPhone()
                                : "+1-555-0199";
                        User newUser = User.builder()
                                .name(name)
                                .email(effectiveEmail)
                                .passwordHash("$2a$10$e8w4Gv7M9P5h5XhL3Lq5xO0f1D8lM7q5r3B6A9C8D7E6F5G4H3I2J")
                                .phone(phone)
                                .role(Role.CITIZEN)
                                .build();
                        return userRepository.save(newUser);
                    });
        } else if (request.getCitizenId() != null) {
            citizen = userRepository.findById(request.getCitizenId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getCitizenId()));
        } else if (request.getCitizenName() != null && !request.getCitizenName().trim().isEmpty()) {
            String name = request.getCitizenName();
            citizen = userRepository.findAll().stream()
                    .filter(u -> u.getName().equalsIgnoreCase(name))
                    .findFirst()
                    .orElseGet(() -> {
                        User newUser = User.builder()
                                .name(name)
                                .email(name.toLowerCase().replaceAll("\\s+", "") + "@example.com")
                                .passwordHash("$2a$10$e8w4Gv7M9P5h5XhL3Lq5xO0f1D8lM7q5r3B6A9C8D7E6F5G4H3I2J")
                                .phone(request.getCitizenPhone() != null ? request.getCitizenPhone() : "+1-555-0199")
                                .role(Role.CITIZEN)
                                .build();
                        return userRepository.save(newUser);
                    });
        } else {
            citizen = userRepository.findAll().stream().filter(u -> u.getRole() == Role.CITIZEN).findFirst()
                    .orElseGet(() -> {
                        User newUser = User.builder()
                                .name("Citizen Reporter")
                                .email("citizen.reporter@floodguard.org")
                                .passwordHash("$2a$10$e8w4Gv7M9P5h5XhL3Lq5xO0f1D8lM7q5r3B6A9C8D7E6F5G4H3I2J")
                                .phone("+1-555-0199")
                                .role(Role.CITIZEN)
                                .build();
                        return userRepository.save(newUser);
                    });
        }

        // Process image upload if provided
        String imageUrl = request.getImageUrl();
        String storedFileName = null;
        if (image != null && !image.isEmpty()) {
            storedFileName = fileStorageService.storeFile(image);
            imageUrl = "/api/v1/reports/images/" + storedFileName;
        }

        String repSource = (request.getReportSource() != null && !request.getReportSource().trim().isEmpty())
                ? request.getReportSource().trim()
                : "MOBILE_APP";

        // Build entity with high-precision DOUBLE coordinates
        FloodReport report = FloodReport.builder()
                .citizen(citizen)
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .waterLevel(request.getWaterLevel())
                .affectedPeople(request.getAffectedPeople())
                .description(request.getDescription())
                .imageUrl(imageUrl)
                .status(IncidentStatus.PENDING)
                .reportSource(repSource)
                .build();

        FloodReport savedReport = reportRepository.save(report);

        // Process ML Spatial matching, susceptibility classification, and multi-criteria priority
        predictionService.processReportMLAssessment(savedReport);

        // Create initial status history entry
        IncidentStatusHistory history = IncidentStatusHistory.builder()
                .report(savedReport)
                .oldStatus(IncidentStatus.PENDING)
                .newStatus(IncidentStatus.PENDING)
                .changedBy(citizen.getName() + " (" + citizen.getRole().name() + ")")
                .note("Distress report submitted by citizen.")
                .build();
        statusHistoryRepository.save(history);

        // Save ImageAttachment record if file was uploaded
        if (storedFileName != null && image != null) {
            ImageAttachment attachment = ImageAttachment.builder()
                    .report(savedReport)
                    .imageUrl(imageUrl)
                    .fileName(storedFileName)
                    .fileSize(image.getSize())
                    .build();
            imageAttachmentRepository.save(attachment);
        }

        log.info("Saved new Flood Report #{} by {} at ({}, {}) with ML assessment",
                savedReport.getId(), citizen.getEmail(), savedReport.getLatitude(), savedReport.getLongitude());

        // Refresh entity with associations
        FloodReport refreshed = reportRepository.findById(savedReport.getId()).orElse(savedReport);
        return mapToResponse(refreshed);
    }

    @Transactional(readOnly = true)
    public List<FloodReportDto.Response> getMyReports(String citizenEmail) {
        if (citizenEmail != null && !citizenEmail.trim().isEmpty() && !citizenEmail.equalsIgnoreCase("anonymousUser")) {
            User citizen = userRepository.findByEmail(citizenEmail.toLowerCase()).orElse(null);
            if (citizen != null) {
                List<FloodReport> userReports = reportRepository.findByCitizenIdOrderByCreatedAtDesc(citizen.getId());
                return userReports.stream().map(this::mapToResponse).collect(Collectors.toList());
            }
            return Collections.emptyList();
        }
        return Collections.emptyList();
    }

    @Transactional(readOnly = true)
    public FloodReportDto.Response getReportById(Long id) {
        FloodReport report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flood report not found with id: " + id));
        return mapToResponse(report);
    }

    @Transactional(readOnly = true)
    public List<FloodReportDto.Response> getAllReports(IncidentStatus status) {
        List<FloodReport> reports;
        if (status != null) {
            reports = reportRepository.findByStatusOrderByCreatedAtDesc(status);
        } else {
            reports = reportRepository.findAllByOrderByCreatedAtDesc();
        }
        return reports.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FloodReportDto.Response> getPublicReports() {
        return reportRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public FloodReportDto.Response updateReportStatus(Long id, FloodReportDto.StatusUpdateRequest request, String changedBy) {
        FloodReport report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flood report not found with id: " + id));

        IncidentStatus oldStatus = report.getStatus();
        IncidentStatus newStatus = request.getStatus();

        report.setStatus(newStatus);
        FloodReport updatedReport = reportRepository.save(report);

        // Record lifecycle audit
        IncidentStatusHistory history = IncidentStatusHistory.builder()
                .report(updatedReport)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .changedBy(changedBy)
                .note(request.getNote() != null ? request.getNote() : "Status updated to " + newStatus.name())
                .build();
        statusHistoryRepository.save(history);

        log.info("Transitioned Report #{} status from {} to {} by {}", id, oldStatus, newStatus, changedBy);

        return mapToResponse(updatedReport);
    }

    public FloodReportDto.Response mapToResponse(FloodReport report) {
        List<FloodReportDto.StatusHistoryResponse> histories = new ArrayList<>();
        if (report.getStatusHistories() != null) {
            histories = report.getStatusHistories().stream()
                    .map(h -> FloodReportDto.StatusHistoryResponse.builder()
                            .id(h.getId())
                            .oldStatus(h.getOldStatus() != null ? h.getOldStatus().name() : null)
                            .newStatus(h.getNewStatus() != null ? h.getNewStatus().name() : null)
                            .changedBy(h.getChangedBy())
                            .note(h.getNote())
                            .changedAt(h.getChangedAt())
                            .build())
                    .collect(Collectors.toList());
        }

        PriorityLevel priorityLevel = null;
        Double priorityScore = null;
        String priorityExplanation = null;

        if (report.getPriority() != null) {
            priorityLevel = report.getPriority().getPriorityLevel();
            priorityScore = report.getPriority().getPriorityScore();
            priorityExplanation = report.getPriority().getExplanation();
        }

        SusceptibilityLevel susceptibilityLevel = null;
        Double predictionConfidence = null;
        if (report.getPrediction() != null) {
            susceptibilityLevel = report.getPrediction().getSusceptibilityLevel();
            predictionConfidence = report.getPrediction().getConfidence();
        }

        // Resolve Assigned Strike Team and Equipment details
        String assignedTeamName = null;
        String assignedTeamMembers = null;
        String assignedResourcesSummary = null;

        if (report.getAllocations() != null && !report.getAllocations().isEmpty()) {
            List<String> resSummaries = new ArrayList<>();
            for (var alloc : report.getAllocations()) {
                if (alloc.getResource() != null && alloc.getQuantityAllocated() != null && alloc.getQuantityAllocated() > 0) {
                    resSummaries.add(alloc.getQuantityAllocated() + "x " + alloc.getResource().getResourceType().name().replace('_', ' '));
                }
            }
            if (!resSummaries.isEmpty()) {
                assignedResourcesSummary = String.join(" • ", resSummaries);
            }
        }

        if (report.getStatusHistories() != null) {
            for (var h : report.getStatusHistories()) {
                if (h.getNote() != null && h.getNote().contains("Assigned Unit:")) {
                    String extracted = h.getNote().substring(h.getNote().indexOf("Assigned Unit:") + 14).trim();
                    if (extracted.contains(".")) {
                        extracted = extracted.substring(0, extracted.indexOf(".")).trim();
                    }
                    assignedTeamName = extracted;
                    break;
                }
            }
        }

        if (assignedTeamName == null && (report.getStatus() == IncidentStatus.ASSIGNED || report.getStatus() == IncidentStatus.IN_PROGRESS || report.getStatus() == IncidentStatus.COMPLETED)) {
            assignedTeamName = "Alpha NDRF Strike Unit";
        }

        if (assignedTeamName != null) {
            if (assignedTeamName.toLowerCase().contains("bravo")) {
                assignedTeamMembers = "Capt. Johnson (Lead), Sgt. Torres, Medic Diaz, Cpl. Patel";
            } else if (assignedTeamName.toLowerCase().contains("charlie")) {
                assignedTeamMembers = "Dr. Adams (Lead), Nurse Green, Paramedic Wilson, Driver Smith";
            } else if (assignedTeamName.toLowerCase().contains("delta")) {
                assignedTeamMembers = "Capt. Lee (Lead), Sgt. Brooks, Cpl. Zhang, Pvt. Taylor";
            } else {
                assignedTeamMembers = "Capt. Miller (Lead), Lt. Vance (Diver), Sgt. Davis (Paramedic), Cpl. Reed";
            }
        }

        if (assignedResourcesSummary == null && (report.getStatus() == IncidentStatus.ASSIGNED || report.getStatus() == IncidentStatus.IN_PROGRESS || report.getStatus() == IncidentStatus.COMPLETED)) {
            assignedResourcesSummary = "2x Motorized Boats • 1x Ambulance • 1x Medical Team";
        }

        return FloodReportDto.Response.builder()
                .id(report.getId())
                .citizenId(report.getCitizen() != null ? report.getCitizen().getId() : null)
                .citizenName(report.getCitizen() != null ? report.getCitizen().getName() : null)
                .citizenEmail(report.getCitizen() != null ? report.getCitizen().getEmail() : null)
                .citizenPhone(report.getCitizen() != null ? report.getCitizen().getPhone() : null)
                .latitude(report.getLatitude())
                .longitude(report.getLongitude())
                .waterLevel(report.getWaterLevel())
                .affectedPeople(report.getAffectedPeople())
                .description(report.getDescription())
                .imageUrl(report.getImageUrl())
                .status(report.getStatus())
                .reportSource(report.getReportSource() != null ? report.getReportSource() : "MOBILE_APP")
                .susceptibilityLevel(susceptibilityLevel)
                .predictionConfidence(predictionConfidence)
                .priorityLevel(priorityLevel)
                .priorityScore(priorityScore)
                .priorityExplanation(priorityExplanation)
                .assignedTeamName(assignedTeamName)
                .assignedTeamMembers(assignedTeamMembers)
                .assignedResourcesSummary(assignedResourcesSummary)
                .statusHistories(histories)
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }

    @Transactional
    public FloodReportDto.Response ingestSmsReport(String rawSms, String senderPhone) {
        if (rawSms == null || rawSms.trim().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "SMS message content cannot be empty");
        }

        String cleaned = rawSms.trim();
        log.info("Processing inbound emergency SMS telemetry: '{}', Sender: {}", cleaned, senderPhone);

        // Protocol: [FLDRPT|FLOOD|SOS]#<LAT,LON>#<WATER_LEVEL>#<CASUALTIES>#<PHONE>#<DESCRIPTION>
        String[] parts = cleaned.split("#");
        int offset = 0;
        if (parts.length > 0 && (parts[0].equalsIgnoreCase("FLDRPT") || parts[0].equalsIgnoreCase("FLOOD") || parts[0].equalsIgnoreCase("SOS"))) {
            offset = 1;
        }

        Double latitude = 13.0827; // Default Chennai coordinates
        Double longitude = 80.2707;
        String waterLevel = "Waist Level (1.0m) - Hazardous Inundation";
        int casualties = 1;
        String phone = (senderPhone != null && !senderPhone.trim().isEmpty()) ? senderPhone.trim() : "+91-9884011070";
        String description = "Emergency distress signal received via Offline Cellular SMS.";

        // Token 1: Coordinates
        if (parts.length > offset) {
            String coords = parts[offset].trim();
            if (coords.contains(",")) {
                try {
                    String[] latLng = coords.split(",");
                    latitude = Double.parseDouble(latLng[0].trim());
                    longitude = Double.parseDouble(latLng[1].trim());
                } catch (Exception e) {
                    log.warn("Failed to parse coordinates from SMS token '{}', using fallback.", coords);
                }
            }
        }

        // Token 2: Water Level
        if (parts.length > offset + 1) {
            String wlCode = parts[offset + 1].trim().toUpperCase();
            if (wlCode.contains("SUBMERGED") || wlCode.contains("ROOF") || wlCode.contains("CRITICAL")) {
                waterLevel = "Submerged / Rooftop (2.0m+) - Critical Submergence";
            } else if (wlCode.contains("CHEST") || wlCode.contains("1.5")) {
                waterLevel = "Chest Level (1.5m) - Severe Flood Surge";
            } else if (wlCode.contains("WAIST") || wlCode.contains("1.0")) {
                waterLevel = "Waist Level (1.0m) - Hazardous Inundation";
            } else if (wlCode.contains("KNEE") || wlCode.contains("0.5")) {
                waterLevel = "Knee Level (0.5m) - Moderate Waterlogging";
            } else if (wlCode.contains("ANKLE") || wlCode.contains("0.2")) {
                waterLevel = "Ankle Level (0.2m) - Minor Runoff";
            } else if (parts[offset + 1].trim().length() > 3) {
                waterLevel = parts[offset + 1].trim();
            }
        }

        // Token 3: Affected People / Casualties
        if (parts.length > offset + 2) {
            try {
                casualties = Math.max(1, Integer.parseInt(parts[offset + 2].replaceAll("[^0-9]", "")));
            } catch (Exception e) {
                log.warn("Failed to parse casualties count from token '{}', defaulting to 1.", parts[offset + 2]);
            }
        }

        // Token 4: Citizen Phone
        if (parts.length > offset + 3) {
            String parsedPhone = parts[offset + 3].trim();
            if (parsedPhone.length() >= 7) {
                phone = parsedPhone;
            }
        }

        // Token 5: Description / Notes
        if (parts.length > offset + 4) {
            String rawDesc = parts[offset + 4].trim();
            if (!rawDesc.isEmpty()) {
                description = rawDesc;
            }
        }

        String citizenName = "Citizen (SMS " + (phone.length() > 4 ? phone.substring(phone.length() - 4) : phone) + ")";
        String citizenEmail = "sms." + phone.replaceAll("[^0-9]", "") + "@floodguard.org";

        FloodReportDto.CreateRequest request = FloodReportDto.CreateRequest.builder()
                .citizenName(citizenName)
                .citizenEmail(citizenEmail)
                .citizenPhone(phone)
                .latitude(latitude)
                .longitude(longitude)
                .waterLevel(waterLevel)
                .affectedPeople(casualties)
                .description("[OFFLINE SMS DISPATCH] " + description)
                .reportSource("OFFLINE_SMS")
                .build();

        return createReport(request, citizenEmail, null);
    }
}
