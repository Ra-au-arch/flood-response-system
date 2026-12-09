package com.floodresponse.backend.repository;

import com.floodresponse.backend.entity.EnvironmentalData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EnvironmentalDataRepository extends JpaRepository<EnvironmentalData, Long> {
    Optional<EnvironmentalData> findByReportId(Long reportId);
    void deleteByReportId(Long reportId);
}
