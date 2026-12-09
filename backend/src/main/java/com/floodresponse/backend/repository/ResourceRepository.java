package com.floodresponse.backend.repository;

import com.floodresponse.backend.entity.Resource;
import com.floodresponse.backend.entity.enums.ResourceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {
    Optional<Resource> findByResourceType(ResourceType resourceType);
    boolean existsByResourceType(ResourceType resourceType);
}
