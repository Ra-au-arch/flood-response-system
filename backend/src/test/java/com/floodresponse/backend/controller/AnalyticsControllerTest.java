package com.floodresponse.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
public class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetSummaryMetrics() throws Exception {
        mockMvc.perform(get("/api/v1/analytics/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalReports", greaterThanOrEqualTo(0)))
                .andExpect(jsonPath("$.data.totalBoats", greaterThan(0)))
                .andExpect(jsonPath("$.data.responseReadinessScore", greaterThanOrEqualTo(0.0)));
    }

    @Test
    void testGetSusceptibilityDistribution() throws Exception {
        mockMvc.perform(get("/api/v1/analytics/susceptibility-distribution"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.category").value("susceptibility"));
    }

    @Test
    void testGetPriorityDistribution() throws Exception {
        mockMvc.perform(get("/api/v1/analytics/priority-distribution"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.category").value("priority"));
    }
}
