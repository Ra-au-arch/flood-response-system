-- 11. Team Members Table Migration
CREATE TABLE IF NOT EXISTS team_members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rescue_team_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    role VARCHAR(100),
    duty_status VARCHAR(30) NOT NULL DEFAULT 'PRESENT',
    phone VARCHAR(30),
    CONSTRAINT fk_member_team FOREIGN KEY (rescue_team_id) REFERENCES rescue_teams(id) ON DELETE CASCADE
);
