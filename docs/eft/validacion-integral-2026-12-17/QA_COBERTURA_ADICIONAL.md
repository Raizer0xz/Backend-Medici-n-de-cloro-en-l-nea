# Cobertura adicional del backend

Sobre la versión compartida `1a20056e425b7893bc8acf5c1787d8d53b1ae342` se añadieron pruebas de permisos de empresa, validación de tokens JWT, autenticación, recuperación y perfil. No se modificó código de producción.

## Resultado local

- `mvn verify` aprobó 51/51 pruebas, sin fallos, errores ni omitidas.
- JaCoCo registró 923/976 líneas (94,57 %) y 325/484 ramas (67,15 %).
- La cobertura anterior fue de 897/976 líneas (91,91 %) y 294/484 ramas (60,74 %).
- Las pruebas nuevas comprueban aislamiento de empresas, permisos de creación y edición, firma alterada y claves distintas, login, códigos de recuperación de un solo uso, cambio de credenciales y fotografía de perfil.
- Mockito usa el motor de subclases para que las pruebas de repositorios no dependan de la conexión dinámica de agentes Java.

Para repetir, ejecutar `mvn verify` con Java 21. Los informes se generan en `target/site/jacoco/`. Las pruebas usan datos ficticios.
