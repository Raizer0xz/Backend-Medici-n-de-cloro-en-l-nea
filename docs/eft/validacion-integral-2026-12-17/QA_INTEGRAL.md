# Validación integral backend — 17 de diciembre de 2026

> Actualización posterior en [pruebas de revisiones](QA_REVISIONES.md). La API ya conserva ediciones y eliminaciones. El detalle siguiente corresponde a la ejecución anterior.

Proyecto de Omar Piña y Bastián Flores. Base `qa/cierre-pruebas-2026-12-17`. Las ramas de entrega y personales se conservan.

- Maven `verify` aprobado con 30/30 pruebas. JaCoCo cubre 861/939 líneas (91,69 %) y 276/466 ramas (59,23 %). La suite utiliza H2.
- MySQL 8.4.13 aislado con datos ficticios aprobó los cuatro roles, registro autorizado, permisos, mediciones, idempotencia, conflicto por clave reutilizada, historial y alertas.
- La prueba HTTPS con Chromium y PWA conectadas al backend/MySQL verificó inicio de sesión, navegación, permisos, GPS simulado, temperatura, envío sin conexión y sincronización sin duplicar. También verificó edición, CSV, fotos de perfil, acciones y cierre de alertas, alta de granja y trabajador, y rechazo HTTP 403 de escritura del auditor.
- En el ensayo sintético de conciliación se comprobaron 880 mediciones históricas, 5 previas y 4 alertas. La segunda pasada no duplicó datos y el rollback conservó 5 mediciones y 0 alertas de destino. Las migraciones V1–V8 se ejecutaron dos veces en una copia aislada.
- Una comprobación independiente con MariaDB 11.8.9 y su conector validó los flujos básicos de API, permisos e idempotencia. La entrega común mantiene MySQL 8.4. Este ensayo no certifica todas las migraciones en MariaDB.

## Reproducción y límites

Con JDK 21, ejecutar `.\mvnw.cmd -B verify` en Windows o `./mvnw -B verify` en Linux. Para las pruebas de base usar instancias aisladas y datos sintéticos. El ensayo de conciliación no accedió a bases originales. Docker Compose y la sincronización física entre dispositivos siguen pendientes en el equipo de entrega.

El código de edición revisado no expone un historial inmutable de revisiones. Si la pauta exige esa auditoría, falta implementarla y probarla. Los enlaces de correo y WhatsApp requieren confirmación manual y no acreditan recepción real.

[Pruebas anteriores](../cierre-pruebas-2026-12-17/QA_PRUEBAS.md) · [Prueba completa Android/PWA](https://github.com/Raizer0xz/Medicion-de-cloro-en-linea/tree/qa/validacion-integral-2026-12-17)
