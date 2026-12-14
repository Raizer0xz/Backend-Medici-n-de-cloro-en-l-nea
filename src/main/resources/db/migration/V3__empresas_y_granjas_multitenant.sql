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

ALTER TABLE granjas ADD COLUMN IF NOT EXISTS empresa_id BIGINT NULL;
ALTER TABLE granjas ADD COLUMN IF NOT EXISTS logo_url VARCHAR(500) NULL;
ALTER TABLE granjas ADD COLUMN IF NOT EXISTS ubicacion VARCHAR(255) NULL;
ALTER TABLE granjas ADD COLUMN IF NOT EXISTS latitud DECIMAL(10,7) NULL;
ALTER TABLE granjas ADD COLUMN IF NOT EXISTS longitud DECIMAL(10,7) NULL;

-- Each existing farm starts in its own legacy company until an authorized administrator groups it.
INSERT INTO empresas (nombre, activa)
SELECT CONCAT('Empresa historica - ', granjas.nombre), b'1'
FROM granjas
WHERE granjas.empresa_id IS NULL;

UPDATE granjas
JOIN empresas ON empresas.nombre = CONCAT('Empresa historica - ', granjas.nombre)
SET granjas.empresa_id = empresas.id
WHERE granjas.empresa_id IS NULL;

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
CREATE INDEX IF NOT EXISTS idx_granjas_empresa_id ON granjas(empresa_id);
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