package com.floodresponse.backend.entity;

import com.floodresponse.backend.entity.enums.PriorityLevel;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "incident_priorities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncidentPriority {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false, unique = true)
    private FloodReport report;

    @Column(name = "priority_score", nullable = false)
    private Double priorityScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority_level", nullable = false, length = 50)
    private PriorityLevel priorityLevel;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String explanation;
}
