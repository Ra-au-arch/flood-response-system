package com.floodresponse.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
class FloodResponseApplicationTests {

    @Test
    void contextLoads() {
        // Verifies that the Spring Boot ApplicationContext starts up without errors
    }
}
