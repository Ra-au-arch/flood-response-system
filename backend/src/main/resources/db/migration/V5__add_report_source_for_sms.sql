-- ==============================================================================
-- Migration V5: Add report_source column to support Offline SMS Fallback
-- ==============================================================================

ALTER TABLE flood_reports ADD COLUMN IF NOT EXISTS report_source VARCHAR(50) DEFAULT 'MOBILE_APP';
