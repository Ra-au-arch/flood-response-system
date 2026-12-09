-- ==============================================================================
-- Migration V1: Initial Database Schema for Flood Response System
-- ==============================================================================

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(30),
    role VARCHAR(30) NOT NULL DEFAULT 'CITIZEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Flood Reports Table
CREATE TABLE IF NOT EXISTS flood_reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    citizen_id BIGINT NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    water_level VARCHAR(50) NOT NULL,
    affected_people INT NOT NULL DEFAULT 0,
    description TEXT,
    image_url VARCHAR(500),
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_report_citizen FOREIGN KEY (citizen_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 3. Environmental Data Table (Matched from Dataset via Spatial Search)
CREATE TABLE IF NOT EXISTS environmental_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_id BIGINT NOT NULL UNIQUE,
    matched_x DOUBLE NOT NULL,
    matched_y DOUBLE NOT NULL,
    match_distance DOUBLE NOT NULL,
    slope DOUBLE NOT NULL,
    curvature DOUBLE NOT NULL,
    aspect DOUBLE NOT NULL,
    twi DOUBLE NOT NULL,
    flow_accumulation DOUBLE NOT NULL,
    drainage DOUBLE NOT NULL,
    rainfall DOUBLE NOT NULL,
    CONSTRAINT fk_env_report FOREIGN KEY (report_id) REFERENCES flood_reports(id) ON DELETE CASCADE
);

-- 4. ML Predictions Table
CREATE TABLE IF NOT EXISTS predictions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_id BIGINT NOT NULL UNIQUE,
    susceptibility_level VARCHAR(50) NOT NULL,
    confidence DOUBLE NOT NULL,
    model_version VARCHAR(50) NOT NULL,
    prediction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pred_report FOREIGN KEY (report_id) REFERENCES flood_reports(id) ON DELETE CASCADE
);

-- 5. Incident Priority & Decision Support Table
CREATE TABLE IF NOT EXISTS incident_priorities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_id BIGINT NOT NULL UNIQUE,
    priority_score DOUBLE NOT NULL,
    priority_level VARCHAR(50) NOT NULL,
    explanation TEXT NOT NULL,
    CONSTRAINT fk_prio_report FOREIGN KEY (report_id) REFERENCES flood_reports(id) ON DELETE CASCADE
);

-- 6. Resources Inventory Table
CREATE TABLE IF NOT EXISTS resources (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    resource_type VARCHAR(50) NOT NULL UNIQUE,
    total_quantity INT NOT NULL DEFAULT 0,
    available_quantity INT NOT NULL DEFAULT 0
);

-- 7. Rescue Teams Table
CREATE TABLE IF NOT EXISTS rescue_teams (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    team_name VARCHAR(100) NOT NULL UNIQUE,
    members TEXT,
    availability VARCHAR(50) NOT NULL DEFAULT 'AVAILABLE'
);

-- 8. Resource Allocations Table
CREATE TABLE IF NOT EXISTS resource_allocations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_id BIGINT NOT NULL,
    resource_id BIGINT NOT NULL,
    quantity_allocated INT NOT NULL,
    allocated_by VARCHAR(100) NOT NULL,
    allocated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_alloc_report FOREIGN KEY (report_id) REFERENCES flood_reports(id) ON DELETE CASCADE,
    CONSTRAINT fk_alloc_resource FOREIGN KEY (resource_id) REFERENCES resources(id) ON DELETE CASCADE
);

-- 9. Incident Status History Table
CREATE TABLE IF NOT EXISTS incident_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_id BIGINT NOT NULL,
    old_status VARCHAR(50) NOT NULL,
    new_status VARCHAR(50) NOT NULL,
    changed_by VARCHAR(100) NOT NULL,
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    note TEXT,
    CONSTRAINT fk_hist_report FOREIGN KEY (report_id) REFERENCES flood_reports(id) ON DELETE CASCADE
);

-- 10. Image Attachments Table
CREATE TABLE IF NOT EXISTS image_attachments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_size BIGINT NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_img_report FOREIGN KEY (report_id) REFERENCES flood_reports(id) ON DELETE CASCADE
);

-- 11. Team Members Table
CREATE TABLE IF NOT EXISTS team_members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rescue_team_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    role VARCHAR(100),
    duty_status VARCHAR(30) NOT NULL DEFAULT 'PRESENT',
    phone VARCHAR(30),
    CONSTRAINT fk_member_team FOREIGN KEY (rescue_team_id) REFERENCES rescue_teams(id) ON DELETE CASCADE
);

