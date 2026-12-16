# Recuperación verificada de granjas e historial

Fecha de comprobación: 15-12-2026. Alcance: copia de Omar; la fuente se consultó en modo lectura.

## Fuente y respaldo

- El proceso local de XAMPP informa **MariaDB 10.11.19**.
- La fuente tiene las granjas **Granja Los Aromos**, **Granja El Roble** y **Granja Santa Rosa**; 12 puntos en total; 880 mediciones y 4 alertas.
- El respaldo lógico completo se conserva localmente en `.qa-backend/backups/original-mysql-20261215/xampp-medicion_cloro_db.sql` (SHA-256 `06C3B08597894DE0D93AD4E2F965CDEC36F956DBCE11BAE6C4C4FA4508AD0E54`). Está excluido de Git por contener datos de cuentas y no se incluye en el paquete.
- La fuente no tiene coordenadas latitud/longitud en `puntos_medicion`; el mapa debe mostrar “sin coordenadas” para esos puntos.

## Migración aislada

**Revisión del 16-12-2026.** El SHA-256 calculado antes y después de restaurar el archivo disponible fue `06C3B08597894DE0D93AD4E2F965CDEC36F956DBCE11BAE6C4F4FA4508AD0E54`. Difiere en un carácter del valor registrado el día 15, conservado arriba. La causa de la discrepancia no está determinada. Usar la huella observada para identificar la copia ensayada el día 16.

En MariaDB 10.11.19 se restauró esa copia en una instancia nueva sin TCP, con un nombre de esquema independiente. Se excluyeron las instrucciones de creación y selección del esquema original y de eliminación de tablas. Tras cada una de dos ejecuciones completas de V1 a V8 se comparó el contenido de las columnas originales en las ocho tablas, además de las nueve relaciones de clave foránea. Las comparaciones coincidieron y se mantuvieron 880 mediciones, 12 puntos, 3 granjas y 4 alertas. La prueba no modifica la base activa.

Se restauró el respaldo en instancias desechables aisladas de MariaDB 11.4.14 y MySQL 8.4.13. Se aplicaron V1–V8 en ambas. En las dos pruebas permanecieron 3 granjas, 12 puntos, 880 mediciones y 4 alertas; se generaron 3 empresas históricas y se conservaron 2 asociaciones usuario-empresa. La base fuente no recibió escrituras.

## Estado de la base activa de entrega

Los tres nombres originales y sus 12 puntos ya están en la base activa de Omar. Sin embargo, no hay mediciones asociadas a esas tres granjas en ella; la fuente tiene 880. La base activa también conserva una cuarta granja de datos de prueba y 3 mediciones asociadas. No se borró ni sustituyó ninguna fila.

No se importó el historial automáticamente: los IDs de puntos difieren entre las copias (origen 2–13; destino 1–12) y el destino ya tiene IDs de medición 1–3. Una importación directa podría asociar mediciones al punto incorrecto o sobrescribir datos. El historial original permanece en el respaldo íntegro y su integración queda pendiente de una migración con correspondencia por granja/código de punto y reasignación de IDs validada sobre otra copia.

## Acceso por rol

La copia de backend de Omar ahora devuelve a ADMINISTRADOR/JEFATURA las granjas de sus empresas autorizadas; ADMINISTRADOR_PLATAFORMA conserva acceso global. SUPERVISOR y OPERARIO mantienen solo las granjas explícitamente asignadas. Hay una prueba de integración que verifica inclusión de granjas de empresa y aislamiento de otra empresa.

La administración PWA ya permite registrar, editar, asignar y buscar granjas. Esto no modifica asignaciones ni datos de la fuente original. Los puntos sin coordenadas no se ubican en el mapa.

## Evidencia automatizada

- `mvn verify`: 26 pruebas, 0 fallidas, 0 errores; JaCoCo 827/908 líneas (91,08 %), umbral 80 % cumplido.
- Prueba SQL de V1–V8 en MariaDB 11.4.14 y MySQL 8.4.13: aprobada, conteos conservados.
- No se marca como recuperado el historial en la base activa; sigue respaldado y pendiente de mapeo seguro.

## Ensayo lógico con respaldo real — 16/12/2026, 19:17 Chile

Omar ejecutó `node tools/ensayo-historial.mjs` localmente sobre el respaldo privado (SHA-256 `06C3B08597894DE0D93AD4E2F965CDEC36F956DBCE11BAE6C4F4FA4508AD0E54`). La salida compartida muestra código de retorno 0, con los siguientes resultados:

| Control | Resultado |
|---|---:|
| Granjas de origen | 3 |
| Puntos de origen | 12 |
| Mediciones históricas | 880 |
| Alertas históricas | 4 |
| Mediciones previas intactas (destino simulado) | 3 |
| Total de mediciones (simulado) | 883 |
| Inserciones al reintentar | 0 |
| Errores de relación | 0 |

Rechazos verificados: punto ausente, clave ambigua y conflicto histórico. **El destino es SQLite en memoria, no una base MySQL real**. El archivo fuente se leyó sin ejecutar su SQL; no se modificó MySQL ni el respaldo. Falta validar correspondencias y conciliación en una copia real del destino MySQL. La captura no incluye los conteos actuales del destino activo. No se autoriza importación directa.
