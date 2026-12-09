package com.floodresponse.backend.repository;

import com.floodresponse.backend.entity.IncidentStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentStatusHistoryRepository extends JpaRepository<IncidentStatusHistory, Long> {
    List<IncidentStatusHistory> findByReportIdOrderByChangedAtDesc(Long reportId);
    void deleteByReportId(Long reportId);
}
