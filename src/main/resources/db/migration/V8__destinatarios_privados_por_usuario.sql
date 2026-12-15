-- Cada usuario administra su propia lista; no se exponen destinatarios de otros usuarios.
CREATE TABLE IF NOT EXISTS destinatarios_informe (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(180) NULL,
    whatsapp VARCHAR(20) NULL,
    recibe_mediciones BOOLEAN NOT NULL DEFAULT FALSE,
    recibe_informes BOOLEAN NOT NULL DEFAULT TRUE,
    recibe_alertas BOOLEAN NOT NULL DEFAULT FALSE,
    correo_habilitado BOOLEAN NOT NULL DEFAULT TRUE,
    whatsapp_habilitado BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    KEY ix_destinatarios_usuario (usuario_id),
    CONSTRAINT fk_destinatarios_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id) ON DELETE CASCADE
) ENGINE=InnoDB;
