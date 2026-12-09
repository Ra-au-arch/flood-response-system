package com.floodresponse.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.floodresponse.backend.dto.FloodReportDto;
import com.floodresponse.backend.dto.UserDto;
import com.floodresponse.backend.entity.enums.IncidentStatus;
import com.floodresponse.backend.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
public class FloodReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthService authService;

    private String citizenToken;

    @BeforeEach
    void setUp() {
        var loginResponse = authService.login(UserDto.LoginRequest.builder()
                .email("surya@gmail.com")
                .password("password123")
                .build());
        this.citizenToken = loginResponse.getToken();
    }

    @Test
    void testCreateFloodReportAuthenticated() throws Exception {
        FloodReportDto.CreateRequest request = FloodReportDto.CreateRequest.builder()
                .latitude(12.97160000)
                .longitude(79.15950000)
                .waterLevel("Chest Level (1.5m) - Severe Flood Surge")
                .affectedPeople(15)
                .description("Ground floor residential apartments flooded near VIT lake. 15 people trapped on second floor.")
                .build();

        mockMvc.perform(post("/api/v1/reports")
                        .header("Authorization", "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.id", notNullValue()))
                .andExpect(jsonPath("$.data.latitude", is(12.9716)))
                .andExpect(jsonPath("$.data.longitude", is(79.1595)))
                .andExpect(jsonPath("$.data.status", is("PENDING")))
                .andExpect(jsonPath("$.data.priorityLevel", notNullValue()))
                .andExpect(jsonPath("$.data.citizenEmail", is("surya@gmail.com")));
    }

    @Test
    void testGetMyReports() throws Exception {
        mockMvc.perform(get("/api/v1/reports/my-reports")
                        .header("Authorization", "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void testGetPublicReportsWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/v1/reports/public"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));
    }

    @Test
    void testCreateReportUnauthenticatedSucceedsWithFallback() throws Exception {
        FloodReportDto.CreateRequest request = FloodReportDto.CreateRequest.builder()
                .latitude(12.9716)
                .longitude(79.1595)
                .waterLevel("Ankle (0.2m)")
                .affectedPeople(2)
                .description("Small water puddle")
                .build();

        mockMvc.perform(post("/api/v1/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.id").exists());
    }
}
