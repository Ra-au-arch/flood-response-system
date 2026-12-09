package com.floodresponse.backend.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictionResponseDto {

    @JsonProperty("susceptibility_level")
    private String susceptibilityLevel;

    private Double confidence;

    private Map<String, Double> probabilities;

    @JsonProperty("model_version")
    private String modelVersion;

    @JsonProperty("features_used")
    private Map<String, Double> featuresUsed;

    @JsonProperty("spatial_match")
    private SpatialMatchResponseDto spatialMatch;
}
