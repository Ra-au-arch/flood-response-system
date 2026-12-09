package com.floodresponse.backend.repository;

import com.floodresponse.backend.entity.IncidentPriority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IncidentPriorityRepository extends JpaRepository<IncidentPriority, Long> {
    Optional<IncidentPriority> findByReportId(Long reportId);
    void deleteByReportId(Long reportId);
}
