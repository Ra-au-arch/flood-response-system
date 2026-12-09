package com.floodresponse.backend;

import com.floodresponse.backend.entity.FloodReport;
import com.floodresponse.backend.entity.User;
import com.floodresponse.backend.entity.enums.IncidentStatus;
import com.floodresponse.backend.entity.enums.Role;
import com.floodresponse.backend.repository.FloodReportRepository;
import com.floodresponse.backend.repository.ResourceRepository;
import com.floodresponse.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class EntityMappingTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FloodReportRepository floodReportRepository;

    @Autowired
    private ResourceRepository resourceRepository;

    @Test
    void testInitialSeedDataLoaded() {
        List<User> users = userRepository.findAll();
        assertFalse(users.isEmpty(), "Users table should contain seeded users");

        assertTrue(resourceRepository.count() >= 5, "Should have seeded emergency resource categories");
    }

    @Test
    void testCreateNewCitizenAndReport() {
        User citizen = User.builder()
                .name("Jane Developer")
                .email("jane.dev@example.com")
                .passwordHash("$2a$10$demoHashForTestingOnly...")
                .phone("+1-555-9876")
                .role(Role.CITIZEN)
                .build();
        User savedUser = userRepository.save(citizen);
        assertNotNull(savedUser.getId());

        FloodReport report = FloodReport.builder()
                .citizen(savedUser)
                .latitude(13.0850)
                .longitude(80.2800)
                .waterLevel("Knee Level")
                .affectedPeople(4)
                .description("Localized drainage backup near community center.")
                .status(IncidentStatus.PENDING)
                .build();
        FloodReport savedReport = floodReportRepository.save(report);

        assertNotNull(savedReport.getId());
        assertEquals(IncidentStatus.PENDING, savedReport.getStatus());
        assertEquals("Jane Developer", savedReport.getCitizen().getName());
    }
}
