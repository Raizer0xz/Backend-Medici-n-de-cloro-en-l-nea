-- Migración manual para esquemas MariaDB creados antes de la integración de idempotencia y recuperación.
-- Hacer respaldo de la base antes de ejecutar. No elimina ni reemplaza datos existentes.
ALTER TABLE mediciones
    ADD COLUMN IF NOT EXISTS solicitud_id VARCHAR(36) NULL;

ALTER TABLE mediciones
    ADD UNIQUE INDEX IF NOT EXISTS uk_medicion_solicitud (punto_id, registrada_por, solicitud_id);

ALTER TABLE usuarios
    ADD COLUMN IF NOT EXISTS codigo_recuperacion_hash VARCHAR(100) NULL;

ALTER TABLE usuarios
    ADD COLUMN IF NOT EXISTS version_credenciales BIGINT NULL DEFAULT 0;
