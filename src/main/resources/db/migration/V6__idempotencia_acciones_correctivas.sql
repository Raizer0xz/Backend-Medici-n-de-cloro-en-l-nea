-- Las acciones anteriores conservan NULL y siguen relacionadas con su alerta y medición.
SET @cloro_ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'acciones_correctivas' AND COLUMN_NAME = 'client_request_id'
), 'SELECT 1', 'ALTER TABLE acciones_correctivas ADD COLUMN client_request_id VARCHAR(100) NULL');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;

SET @cloro_ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'acciones_correctivas' AND NON_UNIQUE = 0
    GROUP BY INDEX_NAME
    HAVING COUNT(*) = 1 AND SUM(COLUMN_NAME = 'client_request_id' AND SUB_PART IS NULL) = 1
), 'SELECT 1', 'CREATE UNIQUE INDEX uk_acciones_correctivas_client_request_id ON acciones_correctivas (client_request_id)');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;
