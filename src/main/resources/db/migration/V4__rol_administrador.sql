-- Amplía el ENUM legado. Al repetir, preserva el tipo ampliado por V5.
SET @cloro_ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'usuarios' AND COLUMN_NAME = 'rol'
      AND DATA_TYPE = 'enum' AND COLUMN_TYPE NOT LIKE '%ADMINISTRADOR_PLATAFORMA%'
), 'ALTER TABLE usuarios MODIFY COLUMN rol ENUM(''AUDITOR'',''JEFATURA'',''OPERARIO'',''SUPERVISOR'',''ADMINISTRADOR'') NOT NULL', 'SELECT 1');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;
