package com.floodresponse.backend.repository;

import com.floodresponse.backend.entity.FloodReport;
import com.floodresponse.backend.entity.enums.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FloodReportRepository extends JpaRepository<FloodReport, Long> {
    List<FloodReport> findByCitizenIdOrderByCreatedAtDesc(Long citizenId);
    List<FloodReport> findByStatusOrderByCreatedAtDesc(IncidentStatus status);
    List<FloodReport> findAllByOrderByCreatedAtDesc();
    
    @Query("SELECT r FROM FloodReport r LEFT JOIN FETCH r.prediction LEFT JOIN FETCH r.priority ORDER BY r.createdAt DESC")
    List<FloodReport> findAllWithPredictionAndPriority();
    
    long countByStatus(IncidentStatus status);
}
