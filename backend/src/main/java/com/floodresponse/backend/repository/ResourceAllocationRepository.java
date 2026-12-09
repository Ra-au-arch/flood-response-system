package com.floodresponse.backend.repository;

import com.floodresponse.backend.entity.ResourceAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceAllocationRepository extends JpaRepository<ResourceAllocation, Long> {
    List<ResourceAllocation> findByReportId(Long reportId);
    void deleteByReportId(Long reportId);
}
