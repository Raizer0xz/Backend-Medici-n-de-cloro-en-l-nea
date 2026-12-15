-- Aplicar solo con respaldo previo. Amplía el campo para el nuevo rol sin cambiar filas ni claves.
SET @cloro_ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'usuarios' AND COLUMN_NAME = 'rol'
      AND DATA_TYPE = 'varchar' AND CHARACTER_MAXIMUM_LENGTH >= 30 AND IS_NULLABLE = 'NO'
), 'SELECT 1', 'ALTER TABLE usuarios MODIFY COLUMN rol VARCHAR(30) NOT NULL');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;
