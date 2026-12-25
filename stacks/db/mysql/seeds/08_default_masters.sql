-- Seed: 08_default_masters.sql
-- Idempotent synthetic ERP Masters fixtures for demo school (school_id = 1).

SET NAMES utf8mb4;

INSERT INTO `academic_years` (`school_id`, `code`, `label`, `start_date`, `end_date`, `status`, `is_current`) VALUES
  (1, '2025-26', 'Academic Year 2025–26', '2025-06-01', '2026-04-30', 'closed', 0),
  (1, '2026-27', 'Academic Year 2026–27', '2026-06-01', '2027-04-30', 'active', 1)
ON DUPLICATE KEY UPDATE
  `label` = VALUES(`label`),
  `start_date` = VALUES(`start_date`),
  `end_date` = VALUES(`end_date`);

INSERT INTO `fee_heads` (`school_id`, `code`, `name`, `default_amount`, `tax_rate`, `tax_title`, `frequency`, `is_optional`, `is_active`) VALUES
  (1, 'tuition', 'Tuition Fee', 4500.00, 0.00, NULL, 'term', 0, 1),
  (1, 'transport', 'School Bus Transport', 1800.00, 0.00, NULL, 'monthly', 1, 1),
  (1, 'lab_library', 'Science Lab & Library', 900.00, 0.00, NULL, 'annual', 0, 1),
  (1, 'exam', 'Examination Fee', 600.00, 0.00, NULL, 'term', 0, 1)
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `default_amount` = VALUES(`default_amount`),
  `frequency` = VALUES(`frequency`);
