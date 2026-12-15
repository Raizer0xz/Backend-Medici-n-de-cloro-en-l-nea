-- Migración manual para esquemas MySQL y MariaDB anteriores a la idempotencia y recuperación.
-- Hacer respaldo de la base antes de ejecutar. No elimina ni reemplaza datos existentes.
SET @cloro_ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mediciones' AND COLUMN_NAME = 'solicitud_id'
), 'SELECT 1', 'ALTER TABLE mediciones ADD COLUMN solicitud_id VARCHAR(36) NULL');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;

SET @cloro_ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mediciones' AND NON_UNIQUE = 0
    GROUP BY INDEX_NAME
    HAVING COUNT(*) = 3
       AND SUM(SEQ_IN_INDEX = 1 AND COLUMN_NAME = 'punto_id' AND SUB_PART IS NULL) = 1
       AND SUM(SEQ_IN_INDEX = 2 AND COLUMN_NAME = 'registrada_por' AND SUB_PART IS NULL) = 1
       AND SUM(SEQ_IN_INDEX = 3 AND COLUMN_NAME = 'solicitud_id' AND SUB_PART IS NULL) = 1
), 'SELECT 1', 'CREATE UNIQUE INDEX uk_medicion_solicitud ON mediciones (punto_id, registrada_por, solicitud_id)');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;

SET @cloro_ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'usuarios' AND COLUMN_NAME = 'codigo_recuperacion_hash'
), 'SELECT 1', 'ALTER TABLE usuarios ADD COLUMN codigo_recuperacion_hash VARCHAR(100) NULL');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;

SET @cloro_ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'usuarios' AND COLUMN_NAME = 'version_credenciales'
), 'SELECT 1', 'ALTER TABLE usuarios ADD COLUMN version_credenciales BIGINT NULL DEFAULT 0');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;
