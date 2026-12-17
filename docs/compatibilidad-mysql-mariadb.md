# Compatibilidad de migraciones con MySQL y MariaDB

El backend original de Bastián en `600ff30` declara MySQL Connector/J y una
URL `jdbc:mysql:`. La entrega de Omar vuelve a usar ese mismo controlador
y MySQL como motor de ejecución. Ambos mantienen Java, Spring Boot, JPA y el
backend REST modular. La arquitectura compartida usa una sola instancia de la
API y una sola base MySQL. Android y PWA acceden a ella mediante HTTPS.

## Cambios de esquema

Las migraciones conservan las tablas `usuarios`, `granjas`,
`usuario_granjas`, `puntos_medicion`, `mediciones`, `alertas` y
`acciones_correctivas`. Mantienen sus claves y las relaciones entre granjas,
usuarios, puntos, mediciones, alertas y acciones. Las tablas `empresas` y
`usuario_empresas` y la relación `granjas.empresa_id` amplían ese modelo.

- V1 a V3 consultan `information_schema` antes de crear las columnas y los
  índices. El DDL que ejecutan usa sintaxis de MySQL y MariaDB.
- V4 y V5 respetan un campo de rol que ya fue ampliado. Al repetir la
  secuencia, los roles de plataforma conservan su representación.
- V6 agrega `acciones_correctivas.client_request_id` como `VARCHAR(100)`
  nullable y crea un índice único de una sola columna. Las acciones previas
  conservan `NULL`. Si una copia ya contiene identificadores no nulos
  duplicados, la creación del índice se detiene y conserva esas filas.
- V7 incorpora teléfono y fotografía de perfil opcionales.
- V8 crea los destinatarios de informes por cuenta, con una clave foránea hacia usuarios.
- V9 crea el historial de revisiones de mediciones y permite repetir la creación sin borrar datos.

## Reproducir la prueba de migración

En una base de prueba vacía, arrancar el JAR de `600ff30` con
`SPRING_JPA_HIBERNATE_DDL_AUTO=create` genera las siete tablas originales.
Poblar las tablas con datos ficticios, copiar esquema y filas a otra base y
ejecutar V1 a V8 en orden en la copia. Después, arrancar con
`SPRING_JPA_HIBERNATE_DDL_AUTO=validate` y comprobar las filas, las claves
foráneas, el login original, los permisos de operario y supervisor y el
reintento de una acción con la misma clave.

## Resultados verificados

- MySQL 8.4.13. Ambas revisiones del backend arrancaron por separado con
  `ddl-auto=validate` sobre la misma copia migrada. V1–V6 se ejecutaron dos
  veces y conservaron las siete tablas originales, sus nueve claves foráneas
  y el juego de filas ficticias. Ambos backends recuperaron el historial.
- En la entrega de Omar se comprobó el inicio de sesión, el rechazo de
  credenciales incorrectas y solicitudes sin token, el rechazo de escritura
  al operario, el alta y reintento de una acción por el supervisor y la
  conservación del rol `ADMINISTRADOR_PLATAFORMA` al repetir la secuencia.
  Se conservaron dos acciones anteriores con `NULL`. MySQL rechazó una
  inserción directa que repetía un `client_request_id` no nulo.
- MariaDB 11.4.14. El mismo DDL se ejecutó dos veces sobre una copia con la
  estructura y las filas ficticias originales. En esa comprobación se usó
  el conector MariaDB de QA. El backend de entrega usa MySQL Connector/J.
- `mvnw.cmd -B -o verify` aprobó las 22 pruebas H2, con 0 fallos, 0 errores y
  0 omisiones. JaCoCo cubrió 723 de 791 líneas (91,40 %) y superó el umbral.
- Un ensayo local de Compose con una base MySQL vacía comprobó el alta
  ficticia, los roles y la lectura de las mismas filas entre sesiones.

El contrato de registro de cuentas conserva una diferencia previa a esta
corrección. En `600ff30`, `POST /api/v1/auth/registro` admite registro público.
En la entrega de Omar, la misma ruta exige un rol de administración o
jefatura. El ensayo comprobó por API el inicio de sesión con cuentas ya
creadas. El flujo de alta pública del cliente anterior requiere acordar el
acceso antes de compartir una instancia.

Quedan pendientes la validación de un respaldo real autorizado y el ensayo
físico desde Android, iPhone y tablet con una URL HTTPS pública.
