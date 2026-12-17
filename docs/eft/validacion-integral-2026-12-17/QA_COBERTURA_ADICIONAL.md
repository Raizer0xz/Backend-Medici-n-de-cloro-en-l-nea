# Cobertura adicional del backend

Sobre la versión compartida `1a20056e425b7893bc8acf5c1787d8d53b1ae342` se añadieron pruebas de permisos de empresa, JWT, autenticación, recuperación, perfil y alertas. No se modificó código de producción.

## Resultado local

- `mvn verify` aprobó 57/57 pruebas, sin fallos, errores ni omitidas.
- JaCoCo registró 928/976 líneas (95,08 %) y 336/484 ramas (69,42 %).
- La cobertura anterior fue de 897/976 líneas (91,91 %) y 294/484 ramas (60,74 %).
- Se probaron el aislamiento de empresas, roles, firma y vigencia de JWT, login, recuperación de un solo uso, credenciales y perfil.
- Se probaron el cierre de alertas con permisos, acción y medición normal, y la idempotencia de acciones ante solicitudes repetidas o incompatibles.
- Mockito usa el motor de subclases para los repositorios.

Para repetir, ejecutar `mvn verify` con Java 21. Los informes se generan en `target/site/jacoco/`. Las pruebas usan datos ficticios.
