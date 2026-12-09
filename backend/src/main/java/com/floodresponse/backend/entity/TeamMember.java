package com.floodresponse.backend.entity;

import com.floodresponse.backend.entity.enums.MemberDutyStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "team_members")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rescue_team_id", nullable = false)
    private RescueTeam team;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 100)
    private String role; // e.g. Commander, Swiftwater Diver, Paramedic, Drone Pilot

    @Enumerated(EnumType.STRING)
    @Column(name = "duty_status", nullable = false, length = 30)
    @Builder.Default
    private MemberDutyStatus dutyStatus = MemberDutyStatus.PRESENT;

    @Column(length = 30)
    private String phone;
}
