package com.floodresponse.backend.client;

import com.floodresponse.backend.client.dto.PredictionResponseDto;
import com.floodresponse.backend.client.dto.SpatialMatchResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class MLServiceClient {

    private final RestTemplate restTemplate;
    private final String mlServiceUrl;

    public MLServiceClient(
            RestTemplateBuilder builder,
            @Value("${app.ml-service.url:http://localhost:8000}") String mlServiceUrl) {
        this.mlServiceUrl = mlServiceUrl.endsWith("/") ? mlServiceUrl.substring(0, mlServiceUrl.length() - 1) : mlServiceUrl;
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(4))
                .setReadTimeout(Duration.ofSeconds(6))
                .build();
    }

    public SpatialMatchResponseDto findSpatialMatch(Double latitude, Double longitude) {
        String url = mlServiceUrl + "/api/v1/spatial-match";
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("latitude", latitude);
            body.put("longitude", longitude);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            log.info("Querying ML Spatial Engine at {} for ({}, {})", url, latitude, longitude);
            ResponseEntity<SpatialMatchResponseDto> response = restTemplate.postForEntity(url, entity, SpatialMatchResponseDto.class);
            return response.getBody();
        } catch (Exception e) {
            log.warn("ML Service spatial matching unavailable ({}): {}", url, e.getMessage());
            return getFallbackSpatialMatch(latitude, longitude);
        }
    }

    public PredictionResponseDto predictSusceptibility(Double latitude, Double longitude, SpatialMatchResponseDto spatialMatch) {
        String url = mlServiceUrl + "/api/v1/predict";
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("latitude", latitude);
            body.put("longitude", longitude);

            if (spatialMatch != null && spatialMatch.getEnvironmentalData() != null) {
                var env = spatialMatch.getEnvironmentalData();
                body.put("slope", env.getSlope());
                body.put("curvature", env.getCurvature());
                body.put("aspect", env.getAspect());
                body.put("twi", env.getTwi());
                body.put("fa", env.getFlowAccumulation());
                body.put("drainage", env.getDrainage());
                body.put("rainfall", env.getRainfall());
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            log.info("Requesting ML Susceptibility Prediction at {}...", url);
            ResponseEntity<PredictionResponseDto> response = restTemplate.postForEntity(url, entity, PredictionResponseDto.class);
            return response.getBody();
        } catch (Exception e) {
            log.warn("ML Service prediction unavailable ({}): {}", url, e.getMessage());
            return getFallbackPrediction();
        }
    }

    private SpatialMatchResponseDto getFallbackSpatialMatch(Double latitude, Double longitude) {
        return SpatialMatchResponseDto.builder()
                .queryLatitude(latitude)
                .queryLongitude(longitude)
                .matchedX(3.9094)
                .matchedY(7.4431)
                .matchDistanceDeg(0.0)
                .matchDistanceKm(0.0)
                .matchedIndex(0)
                .environmentalData(SpatialMatchResponseDto.EnvironmentalDataDto.builder()
                        .slope(2.5)
                        .curvature(0.02)
                        .aspect(120.0)
                        .twi(12.5)
                        .flowAccumulation(150.0)
                        .drainage(228.0)
                        .rainfall(110.0)
                        .datasetSusceptibility("MODERATE")
                        .build())
                .build();
    }

    private PredictionResponseDto getFallbackPrediction() {
        return PredictionResponseDto.builder()
                .susceptibilityLevel("MODERATE")
                .confidence(0.85)
                .modelVersion("1.0.0-rf-pluvial-fallback")
                .probabilities(Map.of(
                        "LOW", 0.05,
                        "MODERATE", 0.85,
                        "HIGH", 0.08,
                        "VERY_HIGH", 0.02
                ))
                .build();
    }
}
