package com.floodresponse.backend.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpatialMatchResponseDto {

    @JsonProperty("query_latitude")
    private Double queryLatitude;

    @JsonProperty("query_longitude")
    private Double queryLongitude;

    @JsonProperty("matched_x")
    private Double matchedX;

    @JsonProperty("matched_y")
    private Double matchedY;

    @JsonProperty("match_distance_deg")
    private Double matchDistanceDeg;

    @JsonProperty("match_distance_km")
    private Double matchDistanceKm;

    @JsonProperty("matched_index")
    private Integer matchedIndex;

    @JsonProperty("environmental_data")
    private EnvironmentalDataDto environmentalData;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnvironmentalDataDto {
        private Double slope;
        private Double curvature;
        private Double aspect;
        private Double twi;

        @JsonProperty("flow_accumulation")
        private Double flowAccumulation;

        private Double drainage;
        private Double rainfall;

        @JsonProperty("dataset_susceptibility")
        private String datasetSusceptibility;
    }
}
