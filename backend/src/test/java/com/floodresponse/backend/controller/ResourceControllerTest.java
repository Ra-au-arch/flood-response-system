package com.floodresponse.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.floodresponse.backend.dto.FloodReportDto;
import com.floodresponse.backend.dto.ResourceDto;
import com.floodresponse.backend.dto.UserDto;
import com.floodresponse.backend.entity.enums.IncidentStatus;
import com.floodresponse.backend.entity.enums.ResourceType;
import com.floodresponse.backend.service.AuthService;
import com.floodresponse.backend.service.FloodReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
public class ResourceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthService authService;

    @Autowired
    private FloodReportService floodReportService;

    private String adminToken;
    private Long testReportId;

    @BeforeEach
    void setUp() {
        var loginResponse = authService.login(UserDto.LoginRequest.builder()
                .email("raghul.admin@example.com")
                .password("admin123")
                .build());
        this.adminToken = loginResponse.getToken();

        var reportRes = floodReportService.createReport(
                FloodReportDto.CreateRequest.builder()
                        .latitude(13.0827)
                        .longitude(80.2707)
                        .waterLevel("Knee Level")
                        .affectedPeople(4)
                        .description("Test flood distress incident for allocation verification")
                        .citizenName("Surya")
                        .citizenEmail("surya@gmail.com")
                        .build(),
                "surya@gmail.com",
                null
        );
        this.testReportId = reportRes.getId();
    }

    @Test
    void testGetAllResources() throws Exception {
        mockMvc.perform(get("/api/v1/resources"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(5))))
                .andExpect(jsonPath("$.data[?(@.resourceType == 'BOAT')].totalQuantity").exists());
    }

    @Test
    void testGetAllRescueTeams() throws Exception {
        mockMvc.perform(get("/api/v1/rescue-teams"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$.data[0].teamName").isNotEmpty());
    }

    @Test
    void testAllocateResourcesAndVehiclesToReport() throws Exception {
        ResourceDto.AllocationRequest request = ResourceDto.AllocationRequest.builder()
                .teamId(1L)
                .items(List.of(
                        ResourceDto.AllocationItem.builder()
                                .resourceType(ResourceType.BOAT)
                                .quantity(2)
                                .build(),
                        ResourceDto.AllocationItem.builder()
                                .resourceType(ResourceType.AMBULANCE)
                                .quantity(1)
                                .build()
                ))
                .note("Assigned Alpha NDRF Strike Unit with 2 motorized boats and 1 ambulance.")
                .targetStatus(IncidentStatus.ASSIGNED)
                .build();

        mockMvc.perform(post("/api/v1/reports/" + testReportId + "/allocate")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.reportId").value(testReportId))
                .andExpect(jsonPath("$.data.newStatus").value("ASSIGNED"))
                .andExpect(jsonPath("$.data.assignedTeam").isNotEmpty())
                .andExpect(jsonPath("$.data.allocatedResources", hasSize(2)));
    }

    @Test
    void testGetReportAllocations() throws Exception {
        mockMvc.perform(get("/api/v1/reports/" + testReportId + "/allocations")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }
}
