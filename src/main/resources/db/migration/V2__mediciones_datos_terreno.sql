-- MigraciÃ³n aditiva y opcional. No modifica ni elimina datos de mediciones existentes.
ALTER TABLE mediciones
    ADD COLUMN IF NOT EXISTS temperatura_agua_c DECIMAL(5,2) NULL,
    ADD COLUMN IF NOT EXISTS temperatura_ambiente_c DECIMAL(5,2) NULL,
    ADD COLUMN IF NOT EXISTS humedad_porcentaje DECIMAL(5,2) NULL,
    ADD COLUMN IF NOT EXISTS latitud DECIMAL(10,7) NULL,
    ADD COLUMN IF NOT EXISTS longitud DECIMAL(10,7) NULL,
    ADD COLUMN IF NOT EXISTS precision_gps_metros DECIMAL(10,2) NULL,
    ADD COLUMN IF NOT EXISTS instrumento VARCHAR(120) NULL,
    ADD COLUMN IF NOT EXISTS metodo VARCHAR(120) NULL,
    ADD COLUMN IF NOT EXISTS observaciones VARCHAR(1000) NULL,
    ADD COLUMN IF NOT EXISTS tipo_cloro VARCHAR(30) NULL,
    ADD COLUMN IF NOT EXISTS recibida_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

CREATE INDEX IF NOT EXISTS idx_mediciones_recibida_en ON mediciones (recibida_en);