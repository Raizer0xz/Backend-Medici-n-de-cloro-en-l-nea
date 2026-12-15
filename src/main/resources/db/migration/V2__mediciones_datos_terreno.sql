-- MigraciÃ³n aditiva y opcional. No modifica ni elimina datos de mediciones existentes.
SELECT GROUP_CONCAT(pendientes.clausula ORDER BY pendientes.orden SEPARATOR ', ')
INTO @cloro_columnas
FROM (
    SELECT 1 AS orden, 'temperatura_agua_c' AS nombre, 'ADD COLUMN temperatura_agua_c DECIMAL(5,2) NULL' AS clausula
    UNION ALL SELECT 2, 'temperatura_ambiente_c', 'ADD COLUMN temperatura_ambiente_c DECIMAL(5,2) NULL'
    UNION ALL SELECT 3, 'humedad_porcentaje', 'ADD COLUMN humedad_porcentaje DECIMAL(5,2) NULL'
    UNION ALL SELECT 4, 'latitud', 'ADD COLUMN latitud DECIMAL(10,7) NULL'
    UNION ALL SELECT 5, 'longitud', 'ADD COLUMN longitud DECIMAL(10,7) NULL'
    UNION ALL SELECT 6, 'precision_gps_metros', 'ADD COLUMN precision_gps_metros DECIMAL(10,2) NULL'
    UNION ALL SELECT 7, 'instrumento', 'ADD COLUMN instrumento VARCHAR(120) NULL'
    UNION ALL SELECT 8, 'metodo', 'ADD COLUMN metodo VARCHAR(120) NULL'
    UNION ALL SELECT 9, 'observaciones', 'ADD COLUMN observaciones VARCHAR(1000) NULL'
    UNION ALL SELECT 10, 'tipo_cloro', 'ADD COLUMN tipo_cloro VARCHAR(30) NULL'
    UNION ALL SELECT 11, 'recibida_en', 'ADD COLUMN recibida_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP'
    UNION ALL SELECT 12, 'version', 'ADD COLUMN version BIGINT NOT NULL DEFAULT 0'
) AS pendientes
WHERE NOT EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mediciones' AND COLUMN_NAME = pendientes.nombre
);
SET @cloro_ddl = COALESCE(CONCAT('ALTER TABLE mediciones ', @cloro_columnas), 'SELECT 1');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;

SET @cloro_ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'mediciones'
      AND COLUMN_NAME = 'recibida_en' AND SEQ_IN_INDEX = 1 AND SUB_PART IS NULL
), 'SELECT 1', 'CREATE INDEX idx_mediciones_recibida_en ON mediciones (recibida_en)');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;
