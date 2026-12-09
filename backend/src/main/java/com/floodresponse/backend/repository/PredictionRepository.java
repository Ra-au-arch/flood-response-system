package com.floodresponse.backend.repository;

import com.floodresponse.backend.entity.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PredictionRepository extends JpaRepository<Prediction, Long> {
    Optional<Prediction> findByReportId(Long reportId);
    void deleteByReportId(Long reportId);
}
