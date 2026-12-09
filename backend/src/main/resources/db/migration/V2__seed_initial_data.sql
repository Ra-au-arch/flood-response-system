-- ==============================================================================
-- Migration V2: Seed Initial Master Data & Demo Records
-- ==============================================================================

-- 1. Seed Initial Users (Password: password123 for demo)
INSERT INTO users (id, name, email, password_hash, phone, role, created_at)
VALUES 
(1, 'Admin Commander', 'admin@floodresponse.org', '$2a$10$7EqJtq98hPqEX7fNZaFWoO.8C4yP0wZ5F1sQ.gP0wZ5F1sQ.gP0wZ', '+1-800-555-0199', 'ADMIN', CURRENT_TIMESTAMP),
(2, 'John Citizen', 'john@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO.8C4yP0wZ5F1sQ.gP0wZ5F1sQ.gP0wZ', '+1-555-0143', 'CITIZEN', CURRENT_TIMESTAMP),
(3, 'Sarah Connor', 'sarah@example.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoO.8C4yP0wZ5F1sQ.gP0wZ5F1sQ.gP0wZ', '+1-555-0177', 'CITIZEN', CURRENT_TIMESTAMP);

-- 2. Seed Initial Resources
INSERT INTO resources (id, resource_type, total_quantity, available_quantity)
VALUES 
(1, 'RESCUE_TEAM', 10, 8),
(2, 'BOAT', 25, 20),
(3, 'AMBULANCE', 15, 12),
(4, 'MEDICAL_TEAM', 8, 6),
(5, 'FOOD_KIT', 500, 450);

-- 3. Seed Initial Rescue Teams
INSERT INTO rescue_teams (id, team_name, members, availability)
VALUES 
(1, 'Alpha NDRF Strike Unit', 'Capt. Miller, Lt. Vance, Sgt. Davis, Cpl. Reed', 'AVAILABLE'),
(2, 'Bravo Swiftwater Rescue', 'Capt. Johnson, Sgt. Torres, Medic Diaz, Cpl. Patel', 'AVAILABLE'),
(3, 'Charlie Medical Evac Unit', 'Dr. Adams, Nurse Green, Paramedic Wilson, Driver Smith', 'AVAILABLE'),
(4, 'Delta Amphibious Task Force', 'Capt. Lee, Sgt. Brooks, Cpl. Zhang, Pvt. Taylor', 'STANDBY');

-- 4. Seed Sample Flood Incidents
INSERT INTO flood_reports (id, citizen_id, latitude, longitude, water_level, affected_people, description, image_url, status, created_at)
VALUES 
(1, 2, 13.0827, 80.2707, 'Chest Level (1.5m)', 35, 'Severe water surge entering residential colony ground floors. Elderly residents stranded.', 'https://images.unsplash.com/photo-1547683905-f686c993aae5', 'IN_PROGRESS', CURRENT_TIMESTAMP),
(2, 3, 13.0604, 80.2496, 'Submerged / Rooftop (2.5m)', 80, 'Main market intersection completely inundated. 80+ people taking shelter on building roofs.', 'https://images.unsplash.com/photo-1514632595-4944383f2737', 'ASSIGNED', CURRENT_TIMESTAMP),
(3, 2, 13.0418, 80.2541, 'Knee Level (0.5m)', 8, 'Water logging on road obstructing traffic. Light runoff in compound.', 'https://images.unsplash.com/photo-1544620347-c4fd4a3d5957', 'PENDING', CURRENT_TIMESTAMP);

-- 5. Seed Environmental Data for Reports
INSERT INTO environmental_data (id, report_id, matched_x, matched_y, match_distance, slope, curvature, aspect, twi, flow_accumulation, drainage, rainfall)
VALUES 
(1, 1, 80.2705, 13.0825, 0.00028, 2.1, 0.04, 135.0, 14.8, 1250.0, 45.0, 310.5),
(2, 2, 80.2498, 13.0602, 0.00024, 0.8, 0.01, 180.0, 18.5, 3400.0, 20.0, 420.0),
(3, 3, 80.2540, 13.0420, 0.00022, 5.4, 0.12, 90.0, 8.2, 320.0, 180.0, 150.0);

-- 6. Seed Predictions
INSERT INTO predictions (id, report_id, susceptibility_level, confidence, model_version, prediction_date)
VALUES 
(1, 1, 'HIGH', 0.89, 'v1.0-rf-seed', CURRENT_TIMESTAMP),
(2, 2, 'VERY_HIGH', 0.96, 'v1.0-rf-seed', CURRENT_TIMESTAMP),
(3, 3, 'LOW', 0.82, 'v1.0-rf-seed', CURRENT_TIMESTAMP);

-- 7. Seed Incident Priorities
INSERT INTO incident_priorities (id, report_id, priority_score, priority_level, explanation)
VALUES 
(1, 1, 4.15, 'CRITICAL', 'Critical priority because location has High flood susceptibility, water level is Chest Level, and 35 people are trapped.'),
(2, 2, 4.85, 'CRITICAL', 'Critical priority because location has Very High flood susceptibility, water level is Submerged/Rooftop, and over 80 casualties are stranded.'),
(3, 3, 1.80, 'LOW', 'Low priority: low susceptibility zone with minor knee-level waterlogging and 8 individuals affected.');

-- 8. Seed Resource Allocations
INSERT INTO resource_allocations (id, report_id, resource_id, quantity_allocated, allocated_by, allocated_at)
VALUES 
(1, 1, 1, 1, 'Admin Commander', CURRENT_TIMESTAMP),
(2, 1, 2, 2, 'Admin Commander', CURRENT_TIMESTAMP),
(3, 2, 1, 1, 'Admin Commander', CURRENT_TIMESTAMP),
(4, 2, 2, 3, 'Admin Commander', CURRENT_TIMESTAMP);

-- 9. Seed Incident Status History
INSERT INTO incident_status_history (id, report_id, old_status, new_status, changed_by, changed_at, note)
VALUES 
(1, 1, 'PENDING', 'ASSIGNED', 'Admin Commander', CURRENT_TIMESTAMP, 'Assigned Alpha NDRF Strike Unit and 2 inflatable boats.'),
(2, 1, 'ASSIGNED', 'IN_PROGRESS', 'Alpha NDRF Strike Unit', CURRENT_TIMESTAMP, 'Team deployed on site. Evacuation of elderly residents commenced.'),
(3, 2, 'PENDING', 'ASSIGNED', 'Admin Commander', CURRENT_TIMESTAMP, 'Assigned Bravo Swiftwater Rescue and 3 motorized boats.');
