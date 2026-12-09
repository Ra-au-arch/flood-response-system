-- ==============================================================================
-- Migration V4: Cleanup Dummy Seed Users (John Citizen, Sarah Connor, Karthik)
-- and dummy legacy reports.
-- ==============================================================================

-- 1. Remove legacy allocations & logs for dummy seed reports
DELETE FROM image_attachments WHERE report_id IN (1, 2, 3);
DELETE FROM incident_status_history WHERE report_id IN (1, 2, 3);
DELETE FROM resource_allocations WHERE report_id IN (1, 2, 3);
DELETE FROM incident_priorities WHERE report_id IN (1, 2, 3);
DELETE FROM predictions WHERE report_id IN (1, 2, 3);
DELETE FROM environmental_data WHERE report_id IN (1, 2, 3);
DELETE FROM flood_reports WHERE id IN (1, 2, 3);

-- 2. Remove dummy users
DELETE FROM users WHERE email IN ('john@example.com', 'sarah@example.com', 'karthik@example.com');
