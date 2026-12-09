package com.floodresponse.backend.service;

import com.floodresponse.backend.client.MLServiceClient;
import com.floodresponse.backend.client.dto.PredictionResponseDto;
import com.floodresponse.backend.client.dto.SpatialMatchResponseDto;
import com.floodresponse.backend.entity.EnvironmentalData;
import com.floodresponse.backend.entity.FloodReport;
import com.floodresponse.backend.entity.IncidentPriority;
import com.floodresponse.backend.entity.Prediction;
import com.floodresponse.backend.entity.enums.PriorityLevel;
import com.floodresponse.backend.entity.enums.SusceptibilityLevel;
import com.floodresponse.backend.repository.EnvironmentalDataRepository;
import com.floodresponse.backend.repository.IncidentPriorityRepository;
import com.floodresponse.backend.repository.PredictionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class PredictionService {

    private final MLServiceClient mlServiceClient;
    private final EnvironmentalDataRepository environmentalDataRepository;
    private final PredictionRepository predictionRepository;
    private final IncidentPriorityRepository incidentPriorityRepository;

    public PredictionService(
            MLServiceClient mlServiceClient,
            EnvironmentalDataRepository environmentalDataRepository,
            PredictionRepository predictionRepository,
            IncidentPriorityRepository incidentPriorityRepository) {
        this.mlServiceClient = mlServiceClient;
        this.environmentalDataRepository = environmentalDataRepository;
        this.predictionRepository = predictionRepository;
        this.incidentPriorityRepository = incidentPriorityRepository;
    }

    @Transactional
    public void processReportMLAssessment(FloodReport report) {
        log.info("Starting ML pipeline and spatial assessment for Report #{}...", report.getId());

        // 1. Spatial Nearest-Neighbor Match
        SpatialMatchResponseDto spatialMatch = mlServiceClient.findSpatialMatch(report.getLatitude(), report.getLongitude());
        if (spatialMatch != null && spatialMatch.getEnvironmentalData() != null) {
            var env = spatialMatch.getEnvironmentalData();
            EnvironmentalData environmentalData = environmentalDataRepository.findByReportId(report.getId())
                    .orElseGet(() -> EnvironmentalData.builder().report(report).build());

            environmentalData.setMatchedX(spatialMatch.getMatchedX());
            environmentalData.setMatchedY(spatialMatch.getMatchedY());
            environmentalData.setMatchDistance(spatialMatch.getMatchDistanceKm());
            environmentalData.setSlope(env.getSlope());
            environmentalData.setCurvature(env.getCurvature());
            environmentalData.setAspect(env.getAspect());
            environmentalData.setTwi(env.getTwi());
            environmentalData.setFlowAccumulation(env.getFlowAccumulation());
            environmentalData.setDrainage(env.getDrainage());
            environmentalData.setRainfall(env.getRainfall());

            EnvironmentalData savedEnv = environmentalDataRepository.save(environmentalData);
            report.setEnvironmentalData(savedEnv);
            log.info("Saved Environmental Data for Report #{} (Matched point: {}, {})", report.getId(), spatialMatch.getMatchedX(), spatialMatch.getMatchedY());
        }

        // 2. ML Susceptibility Classification
        PredictionResponseDto predictionDto = mlServiceClient.predictSusceptibility(report.getLatitude(), report.getLongitude(), spatialMatch);
        SusceptibilityLevel susceptibility = mapSusceptibilityLevel(predictionDto.getSusceptibilityLevel());
        Double confidence = predictionDto.getConfidence() != null ? predictionDto.getConfidence() : 0.85;
        String modelVersion = predictionDto.getModelVersion() != null ? predictionDto.getModelVersion() : "1.0.0-rf-pluvial";

        Prediction prediction = predictionRepository.findByReportId(report.getId())
                .orElseGet(() -> Prediction.builder().report(report).build());
        prediction.setSusceptibilityLevel(susceptibility);
        prediction.setConfidence(confidence);
        prediction.setModelVersion(modelVersion);

        Prediction savedPred = predictionRepository.save(prediction);
        report.setPrediction(savedPred);
        log.info("Saved ML Prediction for Report #{}: {} (Confidence: {}%)", report.getId(), susceptibility, Math.round(confidence * 100));

        // 3. Multi-Criteria Priority Evaluation
        evaluateAndSaveIncidentPriority(report, susceptibility, confidence);
    }

    private void evaluateAndSaveIncidentPriority(FloodReport report, SusceptibilityLevel susceptibility, Double confidence) {
        // Dynamic Impact-Driven Multi-Criteria Weights:
        // 0.40 * Human Life Impact (Casualties Stranded)
        // 0.35 * Hazard Severity (Water Level & Immersion Risk)
        // 0.25 * Environmental Vulnerability (ML Terrain Susceptibility via KDTree)
        double casualtyWeight = getCasualtyWeight(report.getAffectedPeople());
        double waterWeight = getWaterLevelWeight(report.getWaterLevel());
        double mlWeight = getSusceptibilityWeight(susceptibility);

        double rawScore = (0.40 * casualtyWeight) + (0.35 * waterWeight) + (0.25 * mlWeight);
        double score = Math.round(rawScore * 100.0) / 100.0;

        PriorityLevel priorityLevel;
        if (score >= 3.8) {
            priorityLevel = PriorityLevel.CRITICAL;
        } else if (score >= 2.8) {
            priorityLevel = PriorityLevel.HIGH;
        } else if (score >= 2.0) {
            priorityLevel = PriorityLevel.MEDIUM;
        } else {
            priorityLevel = PriorityLevel.LOW;
        }

        String explanation = String.format(
                "%s Priority (Score %.2f/5.0): Dynamic Impact Evaluation for %d stranded casualties (Impact factor: %.1f), observed '%s' (Hazard factor: %.1f) in %s flood susceptibility zone (Confidence %.1f%%).",
                priorityLevel.name(),
                score,
                report.getAffectedPeople() != null ? report.getAffectedPeople() : 0,
                casualtyWeight,
                report.getWaterLevel() != null ? report.getWaterLevel() : "Unknown",
                waterWeight,
                susceptibility.name(),
                confidence * 100
        );

        IncidentPriority priority = incidentPriorityRepository.findByReportId(report.getId())
                .orElseGet(() -> IncidentPriority.builder().report(report).build());

        priority.setPriorityScore(score);
        priority.setPriorityLevel(priorityLevel);
        priority.setExplanation(explanation);

        IncidentPriority savedPriority = incidentPriorityRepository.save(priority);
        report.setPriority(savedPriority);
        log.info("Evaluated Dynamic Incident Priority for Report #{}: {} (Score: {})", report.getId(), priorityLevel, score);
    }

    private double getSusceptibilityWeight(SusceptibilityLevel level) {
        if (level == null) return 2.5;
        return switch (level) {
            case VERY_HIGH -> 5.0;
            case HIGH -> 3.8;
            case MODERATE -> 2.5;
            case LOW -> 1.5;
            case VERY_LOW -> 1.0;
            default -> 2.5;
        };
    }

    private double getWaterLevelWeight(String waterLevel) {
        if (waterLevel == null) return 2.0;
        String wl = waterLevel.toLowerCase();
        if (wl.contains("submerged") || wl.contains("rooftop") || wl.contains("2.5m") || wl.contains("2.0m")) return 5.0;
        if (wl.contains("chest") || wl.contains("1.5m")) return 4.2;
        if (wl.contains("waist") || wl.contains("1.0m")) return 3.2;
        if (wl.contains("knee") || wl.contains("0.5m")) return 2.2;
        if (wl.contains("ankle") || wl.contains("0.2m")) return 1.2;
        return 2.0;
    }

    private double getCasualtyWeight(Integer affected) {
        if (affected == null || affected <= 0) return 1.0;
        if (affected == 1) return 2.0;
        if (affected >= 20) return 5.0;
        if (affected >= 10) return 4.5;
        if (affected >= 5) return 3.8;
        if (affected >= 2) return 3.0;
        return 2.0;
    }

    private SusceptibilityLevel mapSusceptibilityLevel(String raw) {
        if (raw == null) return SusceptibilityLevel.MODERATE;
        try {
            String clean = raw.trim().toUpperCase().replace(" ", "_");
            return SusceptibilityLevel.valueOf(clean);
        } catch (Exception e) {
            return SusceptibilityLevel.MODERATE;
        }
    }
}
