-- Columnas opcionales; conservan intactos usuarios, roles, relaciones y credenciales.
SET @cloro_ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'usuarios' AND COLUMN_NAME = 'telefono'
), 'SELECT 1', 'ALTER TABLE usuarios ADD COLUMN telefono VARCHAR(30) NULL');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;

SET @cloro_ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'usuarios' AND COLUMN_NAME = 'foto_perfil'
), 'SELECT 1', 'ALTER TABLE usuarios ADD COLUMN foto_perfil LONGBLOB NULL');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;

SET @cloro_ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'usuarios' AND COLUMN_NAME = 'foto_perfil_tipo'
), 'SELECT 1', 'ALTER TABLE usuarios ADD COLUMN foto_perfil_tipo VARCHAR(80) NULL');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;
