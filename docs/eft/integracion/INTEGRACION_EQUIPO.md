# Entrega conjunta EFT — backend MySQL

Rama común `entrega/final-equipo-eft`, base b9be6aa de Omar. El cierre ef2a520 de Bastián (cuatro roles y cuentas de examen) ya está incluido. El kit posterior 14595ad aporta la guía USB; su ZIP compilado se conserva en `kit-eft` como evidencia histórica y debe regenerarse para la entrega común. No se sustituye el árbol por `entrega/original-pc`, que usa MariaDB y antecede a las correcciones MySQL.

- `pom.xml`: mysql-connector-j y H2 para test.
- `application.properties`: jdbc:mysql y com.mysql.cj.jdbc.Driver.
- Migraciones V1–V8 y código de control de acceso preservados.
- Base de ejecución compartida: MySQL 8.4; H2 para test automatizado.
- 28/28 pruebas Maven, 91,41 % cobertura de líneas: evidencia histórica del código 6a46445, no nueva ejecución Maven.
- Nuevas pruebas del simulador de historial con datos ficticios: 4/4 aprobadas en Node 24.24.0, sin errores. Cubren preservación e idempotencia, punto ausente, relación alerta/medición ausente y solicitud duplicada. Sin conexión a un servidor ni acceso a respaldos reales.

## Conciliación con MySQL real (pendiente de ejecución)

La copia aislada capturada el 16/12 contiene origen de 3 granjas, 12 puntos, 880 mediciones y 4 alertas; destino de 4 granjas, 13 puntos, 5 mediciones y 0 alertas. No se altera la fuente ni base activa.

`tools/Ensayar-ConciliacionMySQL.ps1` ejecuta el SQL candidato únicamente sobre un contenedor de QA con nombre `cloro-conciliacion-AAAAMMDD-HHMMSS`, etiqueta `cloro.qa=conciliacion`, red none y sin montajes bind ni volumen nombrado. Comprueba correspondencias por nombre exacto de granja/código de punto y aborta ante ambigüedad o posible solapamiento; reasigna IDs; conserva datos históricos y previas; verifica 885 mediciones y cuatro alertas, e inserción cero en una segunda pasada. No inventa datos de campo ausentes. Fija recibida_en al momento de ensayo y versión 0 para lecturas nuevas. SIEMPRE ROLLBACK, incluso tras un ensayo exitoso; no certifica importación persistente.

El SQL se redactó conforme al esquema inspeccionado; todavía no se ejecutó en MySQL desde este entorno. Ejecutarlo en el contenedor aislado restaurado, guardar solo conteos y resultado, y corregir cualquier problema antes de considerar una importación autorizada en otra copia. Nunca usar con el contenedor activo del proyecto.

## Cierre y examen

La guía USB de Bastián se actualiza en `GUIA_USB_DUOC.md` de Android/PWA. Regenerar el JAR tras `mvnw.cmd -B verify`, con los SHA finales registrados, y empaquetar junto con el APK firmado actualizado. La defensa debe explicar API REST, compatibilidad MySQL, Room/IndexedDB en clientes, roles y pruebas.

[Rama común Android/PWA](https://github.com/Raizer0xz/Medicion-de-cloro-en-linea/tree/entrega/final-equipo-eft) · [Trello](https://trello.com/b/rDLKnuqC/)
