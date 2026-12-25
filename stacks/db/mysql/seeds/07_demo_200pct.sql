-- Seed: 07_demo_200pct.sql
-- Deterministic zero-PII synthetic APAAR IDs & UDISE+ PEN identifiers for School 1 demo students.
-- Strictly idempotent and preserves existing student IDs, names, and Division 5-A membership counts.

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 1;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

START TRANSACTION;

UPDATE `prime_students`
SET
  `apaar_id` = '910000001001',
  `udise_pen` = '20260001001'
WHERE `school_id` = 1 AND `student_id` = 1001;

UPDATE `prime_students`
SET
  `apaar_id` = '910000001002',
  `udise_pen` = '20260001002'
WHERE `school_id` = 1 AND `student_id` = 1002;

UPDATE `prime_students`
SET
  `apaar_id` = '910000001010',
  `udise_pen` = '20260001010'
WHERE `school_id` = 1 AND `student_id` = 1010;

COMMIT;

SET SQL_MODE=@OLD_SQL_MODE;
