package com.floodresponse.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "environmental_data")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnvironmentalData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false, unique = true)
    private FloodReport report;

    @Column(name = "matched_x", nullable = false)
    private Double matchedX;

    @Column(name = "matched_y", nullable = false)
    private Double matchedY;

    @Column(name = "match_distance", nullable = false)
    private Double matchDistance;

    @Column(nullable = false)
    private Double slope;

    @Column(nullable = false)
    private Double curvature;

    @Column(nullable = false)
    private Double aspect;

    @Column(nullable = false)
    private Double twi;

    @Column(name = "flow_accumulation", nullable = false)
    private Double flowAccumulation;

    @Column(nullable = false)
    private Double drainage;

    @Column(nullable = false)
    private Double rainfall;
}
