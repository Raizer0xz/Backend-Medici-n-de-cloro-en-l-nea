-- Aplicar solo con respaldo previo. Amplía el campo para el nuevo rol sin cambiar filas ni claves.
ALTER TABLE usuarios MODIFY COLUMN rol VARCHAR(30) NOT NULL;
