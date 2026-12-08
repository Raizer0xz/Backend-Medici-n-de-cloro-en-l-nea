# Referencia: Clientes de la parcial 3

Este código se conserva como material de referencia para una futura defensa y
no forma parte de la API activa.

Las fuentes Java originales están bajo
`backend/src/main/java/com/example/medicion_cloro_api/cliente/`:

- `Cliente.java`: entidad JPA con RUT, nombre y dirección.
- `ClienteRepository.java`: repositorio JPA.
- `ClienteResponse.java`: respuesta pública de la API.
- `ClienteController.java`: endpoint `GET /api/v1/clientes`.

La prueba de integración original guardaba un cliente de ejemplo, consultaba el
endpoint con un token y verificaba `rut`, `nombre` y `direccion` en la respuesta.
