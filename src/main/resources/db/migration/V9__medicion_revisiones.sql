-- Historial de ediciones y eliminaciones. Se conserva incluso si se elimina la medición.
CREATE TABLE IF NOT EXISTS medicion_revisiones (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    medicion_id BIGINT NOT NULL,
    punto_anterior_id BIGINT NOT NULL,
    punto_posterior_id BIGINT NULL,
    tipo VARCHAR(20) NOT NULL,
    actor VARCHAR(180) NOT NULL,
    fecha_utc DATETIME(6) NOT NULL,
    anterior_json TEXT NOT NULL,
    posterior_json TEXT NULL,
    INDEX idx_revision_medicion (medicion_id, id)
);
