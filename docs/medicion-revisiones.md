# Revisiones de mediciones

Las ediciones y eliminaciones autorizadas guardan en la misma transacción una revisión con el usuario, la fecha UTC y una copia de los valores anteriores y posteriores. La eliminación conserva la copia anterior. Los registros de revisión se insertan desde la aplicación y no tienen operaciones de modificación o eliminación en la API.

## Consulta

`GET /api/v1/mediciones/{id}/revisiones` requiere sesión y acceso a las granjas de los puntos involucrados. Devuelve las revisiones en orden descendente. Si la medición existe y no tiene cambios, devuelve una lista vacía. El historial sigue disponible por ID después de eliminar la medición.

Un punto con mediciones o revisiones no puede eliminarse ni trasladarse a otra granja. Así se mantiene la referencia usada para comprobar los permisos sobre el historial.

## Instalación y pruebas

Aplicar `V9__medicion_revisiones.sql` después de V8 en una copia respaldada de la base existente. El script es aditivo y permite repetirse. Hibernate con `ddl-auto=update` también puede crear la tabla en desarrollo. Para una entrega, aplicar primero la migración y verificar el esquema con `ddl-auto=validate`.

Ejecutar `./mvnw -B verify`. La prueba de integración cubre edición, eliminación, valores previos y posteriores, usuario, permisos por granja y protección del punto con historial.

El registro es de solo inserción desde la aplicación. Un administrador directo de la base conserva sus privilegios, por lo que se requieren controles de acceso y respaldos para proteger la evidencia.
