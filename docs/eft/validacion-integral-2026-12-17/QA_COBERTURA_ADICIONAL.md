# Cobertura adicional del backend

Sobre la versión compartida `1a20056e425b7893bc8acf5c1787d8d53b1ae342` se añadieron pruebas de permisos de empresa y validación de tokens JWT. No se modificó código de producción.

## Resultado local

- `mvn verify` aprobó 42/42 pruebas, sin fallos, errores ni omitidas.
- JaCoCo registró 914/976 líneas (93,65 %) y 307/484 ramas (63,43 %).
- La cobertura anterior fue de 897/976 líneas (91,91 %) y 294/484 ramas (60,74 %).
- Las pruebas nuevas comprueban aislamiento de empresas, permisos de creación y edición, normalización de datos, firma alterada, claves distintas y vigencia de tokens.
- Mockito usa el motor de subclases para que las pruebas de repositorios no dependan de la conexión dinámica de agentes Java.

Para repetir, ejecutar `mvn verify` con Java 21. Los informes se generan en `target/site/jacoco/`. Las pruebas usan datos ficticios.
