package com.floodresponse.backend.repository;

import com.floodresponse.backend.entity.ImageAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ImageAttachmentRepository extends JpaRepository<ImageAttachment, Long> {
    Optional<ImageAttachment> findByReportId(Long reportId);
    void deleteByReportId(Long reportId);
}
