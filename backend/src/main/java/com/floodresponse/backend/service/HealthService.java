package com.floodresponse.backend.service;

import com.floodresponse.backend.dto.HealthResponse;
import com.floodresponse.backend.repository.FloodReportRepository;
import com.floodresponse.backend.repository.ResourceRepository;
import com.floodresponse.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class HealthService {

    private final UserRepository userRepository;
    private final FloodReportRepository floodReportRepository;
    private final ResourceRepository resourceRepository;
    private final DataSource dataSource;
    private final Environment environment;

    @Value("${spring.application.name:flood-response-backend}")
    private String applicationName;

    public HealthResponse getSystemHealth() {
        String dbStatus = "UNKNOWN";
        String dbProduct = "UNKNOWN";

        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(2)) {
                dbStatus = "UP";
                dbProduct = connection.getMetaData().getDatabaseProductName() + " " + connection.getMetaData().getDatabaseProductVersion();
            }
        } catch (Exception e) {
            dbStatus = "DOWN: " + e.getMessage();
        }

        long totalReports = 0;
        long totalUsers = 0;
        long totalResources = 0;

        if (dbStatus.startsWith("UP")) {
            try {
                totalReports = floodReportRepository.count();
                totalUsers = userRepository.count();
                totalResources = resourceRepository.count();
            } catch (Exception ignored) {
            }
        }

        Map<String, Object> metrics = new HashMap<>();
        Runtime runtime = Runtime.getRuntime();
        metrics.put("availableProcessors", runtime.availableProcessors());
        metrics.put("freeMemoryBytes", runtime.freeMemory());
        metrics.put("totalMemoryBytes", runtime.totalMemory());
        metrics.put("maxMemoryBytes", runtime.maxMemory());
        metrics.put("activeProfiles", Arrays.toString(environment.getActiveProfiles()));

        return HealthResponse.builder()
                .status(dbStatus.startsWith("UP") ? "UP" : "DEGRADED")
                .application(applicationName)
                .version("1.0.0 (Week 1 Foundation)")
                .environment(Arrays.toString(environment.getActiveProfiles()))
                .timestamp(LocalDateTime.now())
                .database(HealthResponse.DatabaseHealth.builder()
                        .status(dbStatus)
                        .databaseProduct(dbProduct)
                        .totalReports(totalReports)
                        .totalUsers(totalUsers)
                        .totalResources(totalResources)
                        .build())
                .systemMetrics(metrics)
                .build();
    }
}
