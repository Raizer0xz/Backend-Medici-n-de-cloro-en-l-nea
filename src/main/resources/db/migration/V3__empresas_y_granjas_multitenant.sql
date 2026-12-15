-- Additive migration: preserves all existing farm and measurement rows.
CREATE TABLE IF NOT EXISTS empresas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    logo_url VARCHAR(500) NULL,
    ubicacion VARCHAR(255) NULL,
    latitud DECIMAL(10,7) NULL,
    longitud DECIMAL(10,7) NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

SELECT GROUP_CONCAT(pendientes.clausula ORDER BY pendientes.orden SEPARATOR ', ')
INTO @cloro_columnas
FROM (
    SELECT 1 AS orden, 'empresa_id' AS nombre, 'ADD COLUMN empresa_id BIGINT NULL' AS clausula
    UNION ALL SELECT 2, 'logo_url', 'ADD COLUMN logo_url VARCHAR(500) NULL'
    UNION ALL SELECT 3, 'ubicacion', 'ADD COLUMN ubicacion VARCHAR(255) NULL'
    UNION ALL SELECT 4, 'latitud', 'ADD COLUMN latitud DECIMAL(10,7) NULL'
    UNION ALL SELECT 5, 'longitud', 'ADD COLUMN longitud DECIMAL(10,7) NULL'
) AS pendientes
WHERE NOT EXISTS (
    SELECT 1 FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'granjas' AND COLUMN_NAME = pendientes.nombre
);
SET @cloro_ddl = COALESCE(CONCAT('ALTER TABLE granjas ', @cloro_columnas), 'SELECT 1');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;

-- Assign a distinct company to each unassigned farm by ID.
CREATE TEMPORARY TABLE migracion_granjas_empresas (
    granja_id BIGINT NOT NULL PRIMARY KEY,
    empresa_id BIGINT NOT NULL UNIQUE
) ENGINE=InnoDB;

START TRANSACTION;

INSERT INTO migracion_granjas_empresas (granja_id, empresa_id)
SELECT granjas.id,
       (SELECT COALESCE(MAX(id), 0) FROM empresas) + ROW_NUMBER() OVER (ORDER BY granjas.id)
FROM granjas
WHERE granjas.empresa_id IS NULL;

INSERT INTO empresas (id, nombre, activa)
SELECT correspondencia.empresa_id, LEFT(CONCAT('Empresa historica - ', granjas.nombre), 120), b'1'
FROM migracion_granjas_empresas AS correspondencia
JOIN granjas ON granjas.id = correspondencia.granja_id;

UPDATE granjas
JOIN migracion_granjas_empresas AS correspondencia ON granjas.id = correspondencia.granja_id
SET granjas.empresa_id = correspondencia.empresa_id;

COMMIT;

DROP TEMPORARY TABLE migracion_granjas_empresas;

CREATE TABLE IF NOT EXISTS usuario_empresas (
    usuario_id BIGINT NOT NULL,
    empresa_id BIGINT NOT NULL,
    PRIMARY KEY (usuario_id, empresa_id),
    CONSTRAINT fk_usuario_empresas_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT fk_usuario_empresas_empresa FOREIGN KEY (empresa_id) REFERENCES empresas(id)
) ENGINE=InnoDB;


INSERT IGNORE INTO usuario_empresas (usuario_id, empresa_id)
SELECT DISTINCT usuario_granjas.usuario_id, granjas.empresa_id
FROM usuario_granjas
JOIN granjas ON granjas.id = usuario_granjas.granja_id
WHERE granjas.empresa_id IS NOT NULL;
SET @cloro_ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'granjas'
      AND COLUMN_NAME = 'empresa_id' AND SEQ_IN_INDEX = 1 AND SUB_PART IS NULL
), 'SELECT 1', 'CREATE INDEX idx_granjas_empresa_id ON granjas (empresa_id)');
PREPARE cloro_stmt FROM @cloro_ddl;
EXECUTE cloro_stmt;
DEALLOCATE PREPARE cloro_stmt;
SET @fk_empresa_count = (
    SELECT COUNT(*) FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'granjas' AND COLUMN_NAME = 'empresa_id'
      AND REFERENCED_TABLE_NAME = 'empresas'
);
SET @fk_empresa_sql = IF(@fk_empresa_count = 0,
    'ALTER TABLE granjas ADD CONSTRAINT fk_granjas_empresa FOREIGN KEY (empresa_id) REFERENCES empresas(id)',
    'SELECT 1'
);
PREPARE fk_empresa_stmt FROM @fk_empresa_sql;
EXECUTE fk_empresa_stmt;
DEALLOCATE PREPARE fk_empresa_stmt;
