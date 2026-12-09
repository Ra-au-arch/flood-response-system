package com.floodresponse.backend.repository;

import com.floodresponse.backend.entity.RescueTeam;
import com.floodresponse.backend.entity.enums.TeamAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RescueTeamRepository extends JpaRepository<RescueTeam, Long> {
    Optional<RescueTeam> findByTeamName(String teamName);
    boolean existsByTeamName(String teamName);
    List<RescueTeam> findByAvailability(TeamAvailability availability);
}
