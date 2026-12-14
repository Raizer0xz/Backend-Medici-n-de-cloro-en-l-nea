-- Retains the four legacy role values and adds the explicit administrator role.
ALTER TABLE usuarios MODIFY COLUMN rol ENUM('AUDITOR','JEFATURA','OPERARIO','SUPERVISOR','ADMINISTRADOR') NOT NULL;