package com.floodresponse.backend.service;

import com.floodresponse.backend.dto.AnalyticsDto;
import com.floodresponse.backend.entity.FloodReport;
import com.floodresponse.backend.entity.Resource;
import com.floodresponse.backend.entity.enums.IncidentStatus;
import com.floodresponse.backend.entity.enums.PriorityLevel;
import com.floodresponse.backend.entity.enums.ResourceType;
import com.floodresponse.backend.entity.enums.TeamAvailability;
import com.floodresponse.backend.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AnalyticsService {

    private final FloodReportRepository reportRepository;
    private final ResourceRepository resourceRepository;
    private final RescueTeamRepository rescueTeamRepository;
    private final PredictionRepository predictionRepository;
    private final IncidentPriorityRepository priorityRepository;

    public AnalyticsService(
            FloodReportRepository reportRepository,
            ResourceRepository resourceRepository,
            RescueTeamRepository rescueTeamRepository,
            PredictionRepository predictionRepository,
            IncidentPriorityRepository priorityRepository) {
        this.reportRepository = reportRepository;
        this.resourceRepository = resourceRepository;
        this.rescueTeamRepository = rescueTeamRepository;
        this.predictionRepository = predictionRepository;
        this.priorityRepository = priorityRepository;
    }

    @Transactional(readOnly = true)
    public AnalyticsDto.SummaryResponse getSummaryMetrics() {
        List<FloodReport> allReports = reportRepository.findAll();

        long total = allReports.size();
        long pending = allReports.stream().filter(r -> r.getStatus() == IncidentStatus.PENDING).count();
        long assigned = allReports.stream().filter(r -> r.getStatus() == IncidentStatus.ASSIGNED).count();
        long inProgress = allReports.stream().filter(r -> r.getStatus() == IncidentStatus.IN_PROGRESS).count();
        long resolved = allReports.stream().filter(r -> r.getStatus() == IncidentStatus.RESOLVED).count();

        long critical = allReports.stream().filter(r -> r.getPriority() != null && r.getPriority().getPriorityLevel() == PriorityLevel.CRITICAL).count();
        long high = allReports.stream().filter(r -> r.getPriority() != null && r.getPriority().getPriorityLevel() == PriorityLevel.HIGH).count();
        long medium = allReports.stream().filter(r -> r.getPriority() != null && r.getPriority().getPriorityLevel() == PriorityLevel.MEDIUM).count();
        long low = allReports.stream().filter(r -> r.getPriority() != null && r.getPriority().getPriorityLevel() == PriorityLevel.LOW).count();

        long totalCasualties = allReports.stream().mapToLong(r -> r.getAffectedPeople() != null ? r.getAffectedPeople() : 0).sum();

        List<Resource> resources = resourceRepository.findAll();
        int totalBoats = getResourceQty(resources, ResourceType.BOAT, true);
        int availBoats = getResourceQty(resources, ResourceType.BOAT, false);

        int totalAmbulances = getResourceQty(resources, ResourceType.AMBULANCE, true);
        int availAmbulances = getResourceQty(resources, ResourceType.AMBULANCE, false);

        int totalFood = getResourceQty(resources, ResourceType.FOOD_KIT, true);
        int availFood = getResourceQty(resources, ResourceType.FOOD_KIT, false);

        long totalTeams = rescueTeamRepository.count();
        long availTeams = rescueTeamRepository.findByAvailability(TeamAvailability.AVAILABLE).size();

        double readinessScore = (total > 0) ? Math.min(100.0, Math.max(0.0, (1.0 - ((double) pending / (total + 1))) * 100)) : 100.0;
        readinessScore = Math.round(readinessScore * 10.0) / 10.0;

        return AnalyticsDto.SummaryResponse.builder()
                .totalReports(total)
                .pendingReports(pending)
                .assignedReports(assigned)
                .inProgressReports(inProgress)
                .resolvedReports(resolved)
                .criticalPriorityReports(critical)
                .highPriorityReports(high)
                .mediumPriorityReports(medium)
                .lowPriorityReports(low)
                .totalCasualtiesAffected(totalCasualties)
                .totalBoats(totalBoats)
                .availableBoats(availBoats)
                .totalAmbulances(totalAmbulances)
                .availableAmbulances(availAmbulances)
                .totalRescueTeams((int) totalTeams)
                .availableRescueTeams((int) availTeams)
                .totalFoodKits(totalFood)
                .availableFoodKits(availFood)
                .responseReadinessScore(readinessScore)
                .build();
    }

    @Transactional(readOnly = true)
    public AnalyticsDto.DistributionResponse getSusceptibilityDistribution() {
        Map<String, Long> counts = new HashMap<>();
        counts.put("VERY_HIGH", 0L);
        counts.put("HIGH", 0L);
        counts.put("MODERATE", 0L);
        counts.put("LOW", 0L);

        predictionRepository.findAll().forEach(p -> {
            if (p.getSusceptibilityLevel() != null) {
                String key = p.getSusceptibilityLevel().name();
                counts.put(key, counts.getOrDefault(key, 0L) + 1);
            }
        });

        return AnalyticsDto.DistributionResponse.builder()
                .category("susceptibility")
                .counts(counts)
                .build();
    }

    @Transactional(readOnly = true)
    public AnalyticsDto.DistributionResponse getPriorityDistribution() {
        Map<String, Long> counts = new HashMap<>();
        counts.put("CRITICAL", 0L);
        counts.put("HIGH", 0L);
        counts.put("MEDIUM", 0L);
        counts.put("LOW", 0L);

        priorityRepository.findAll().forEach(p -> {
            if (p.getPriorityLevel() != null) {
                String key = p.getPriorityLevel().name();
                counts.put(key, counts.getOrDefault(key, 0L) + 1);
            }
        });

        return AnalyticsDto.DistributionResponse.builder()
                .category("priority")
                .counts(counts)
                .build();
    }

    private int getResourceQty(List<Resource> resources, ResourceType type, boolean total) {
        return resources.stream()
                .filter(r -> r.getResourceType() == type)
                .findFirst()
                .map(r -> total ? (r.getTotalQuantity() != null ? r.getTotalQuantity() : 0)
                                : (r.getAvailableQuantity() != null ? r.getAvailableQuantity() : 0))
                .orElse(0);
    }
}
