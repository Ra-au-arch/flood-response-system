package com.floodresponse.backend.entity;

import com.floodresponse.backend.entity.enums.SusceptibilityLevel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "predictions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false, unique = true)
    private FloodReport report;

    @Enumerated(EnumType.STRING)
    @Column(name = "susceptibility_level", nullable = false, length = 50)
    private SusceptibilityLevel susceptibilityLevel;

    @Column(nullable = false)
    private Double confidence;

    @Column(name = "model_version", nullable = false, length = 50)
    private String modelVersion;

    @CreationTimestamp
    @Column(name = "prediction_date", updatable = false)
    private LocalDateTime predictionDate;
}
