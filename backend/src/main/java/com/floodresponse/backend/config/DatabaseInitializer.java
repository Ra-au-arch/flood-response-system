package com.floodresponse.backend.config;

import com.floodresponse.backend.entity.RescueTeam;
import com.floodresponse.backend.entity.Resource;
import com.floodresponse.backend.entity.User;
import com.floodresponse.backend.entity.enums.ResourceType;
import com.floodresponse.backend.entity.enums.Role;
import com.floodresponse.backend.entity.enums.TeamAvailability;
import com.floodresponse.backend.repository.RescueTeamRepository;
import com.floodresponse.backend.repository.ResourceRepository;
import com.floodresponse.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final UserRepository userRepository;
    private final ResourceRepository resourceRepository;
    private final RescueTeamRepository rescueTeamRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseInitializer(UserRepository userRepository,
                               ResourceRepository resourceRepository,
                               RescueTeamRepository rescueTeamRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.resourceRepository = resourceRepository;
        this.rescueTeamRepository = rescueTeamRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        log.info("Checking and seeding default user accounts, emergency resources, and rescue teams...");

        // 1. Admin Account: Raghul
        seedUserIfNotExists(
                "Raghul (System Administrator)",
                "raghul.admin@example.com",
                "admin123",
                "+91-9876543210",
                Role.ADMIN
        );

        // Alias admin account
        seedUserIfNotExists(
                "Raghul",
                "raghul@floodguard.org",
                "admin123",
                "+91-9876543210",
                Role.ADMIN
        );

        // 2. Citizen Account: Surya
        seedUserIfNotExists(
                "Surya",
                "surya@gmail.com",
                "password123",
                "+91-9876543210",
                Role.CITIZEN
        );

        // 4. Seed Essential Emergency Resources & Vehicles
        seedResourceIfNotExists(ResourceType.BOAT, 25, 20);
        seedResourceIfNotExists(ResourceType.AMBULANCE, 15, 12);
        seedResourceIfNotExists(ResourceType.MEDICAL_TEAM, 10, 8);
        seedResourceIfNotExists(ResourceType.FOOD_KIT, 500, 450);
        seedResourceIfNotExists(ResourceType.RESCUE_TEAM, 12, 10);
        seedResourceIfNotExists(ResourceType.LIFE_JACKET, 200, 185);
        seedResourceIfNotExists(ResourceType.WATER_PUMP, 15, 12);
        seedResourceIfNotExists(ResourceType.DRONE, 6, 5);

        // 5. Seed Rescue Teams
        seedRescueTeamIfNotExists("Alpha NDRF Strike Unit", "Capt. Miller, Lt. Vance, Sgt. Davis, Cpl. Reed", TeamAvailability.AVAILABLE);
        seedRescueTeamIfNotExists("Bravo Swiftwater Rescue", "Capt. Johnson, Sgt. Torres, Medic Diaz, Cpl. Patel", TeamAvailability.AVAILABLE);
        seedRescueTeamIfNotExists("Charlie Medical Evac Unit", "Dr. Adams, Nurse Green, Paramedic Wilson, Driver Smith", TeamAvailability.AVAILABLE);
        seedRescueTeamIfNotExists("Delta Amphibious Task Force", "Capt. Lee, Sgt. Brooks, Cpl. Zhang, Pvt. Taylor", TeamAvailability.STANDBY);
        seedRescueTeamIfNotExists("Echo Reconnaissance Drone Squad", "Operator Ross, Tech Miller, Scout Davies", TeamAvailability.AVAILABLE);

        log.info("Database initialization completed successfully.");
    }

    private void seedUserIfNotExists(String name, String email, String rawPassword, String phone, Role role) {
        User user = userRepository.findByEmail(email.toLowerCase()).orElse(null);
        if (user == null) {
            user = User.builder()
                    .name(name)
                    .email(email.toLowerCase())
                    .passwordHash(passwordEncoder.encode(rawPassword))
                    .phone(phone)
                    .role(role)
                    .build();
            userRepository.save(user);
            log.info("Seeded [{}] account: {} (Password: {})", role, email, rawPassword);
        } else {
            user.setPasswordHash(passwordEncoder.encode(rawPassword));
            user.setName(name);
            user.setPhone(phone);
            userRepository.save(user);
            log.info("Updated [{}] account: {} (Password: {})", role, email, rawPassword);
        }
    }

    private void seedResourceIfNotExists(ResourceType type, int total, int available) {
        if (!resourceRepository.existsByResourceType(type)) {
            Resource resource = Resource.builder()
                    .resourceType(type)
                    .totalQuantity(total)
                    .availableQuantity(available)
                    .build();
            resourceRepository.save(resource);
            log.info("Seeded emergency resource: {} (Qty: {})", type, total);
        }
    }

    private void seedRescueTeamIfNotExists(String name, String members, TeamAvailability availability) {
        if (!rescueTeamRepository.existsByTeamName(name)) {
            RescueTeam team = RescueTeam.builder()
                    .teamName(name)
                    .members(members)
                    .availability(availability)
                    .build();
            rescueTeamRepository.save(team);
            log.info("Seeded rescue team: {}", name);
        }
    }
}
