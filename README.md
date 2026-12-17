# Medición de cloro API

API REST con Spring Boot 4.2, Java 21 y MySQL para usuarios, granjas, puntos de
medición, mediciones, alertas y acciones correctivas.

## Entrega de Omar Piña

La rama `entrega/omar-eft-2026-12-14` reúne los cambios de
[mediciones de terreno y acceso por empresa](https://github.com/Raizer0xz/Backend-Medici-n-de-cloro-en-l-nea/commit/657504f)
y la [corrección de la migración V3](https://github.com/Raizer0xz/Backend-Medici-n-de-cloro-en-l-nea/commit/5c3e2ef).
Los clientes, el APK de evaluación, los informes y los siete PDF están en la
[rama Android y PWA](https://github.com/Raizer0xz/Medicion-de-cloro-en-linea/tree/entrega/omar-eft-2026-12-14).

## Requisitos

- Java 21
- MySQL 8.4

## MySQL local

Inicia una instancia MySQL, usa una base de evaluación y configura `DB_URL`,
`DB_USERNAME` y `DB_PASSWORD` con las credenciales de esa instancia.
La URL JDBC empieza por `jdbc:mysql:`, igual que en el backend original.

Para un esquema anterior de MySQL, restaura el respaldo en una base aislada y
aplica los archivos de `src/main/resources/db/migration/` en orden, de V1 a
V9. Consulta la [compatibilidad y las pruebas de migración](docs/compatibilidad-mysql-mariadb.md).

El entorno local puede inicializar el esquema con Hibernate. Para verificar
un esquema existente, usa `SPRING_JPA_HIBERNATE_DDL_AUTO=validate`. La suite
de pruebas usa H2. Antes de publicar la rama de entrega,
`mvnw.cmd -B -o verify` ejecutó 22 pruebas sin fallos y aprobó el umbral de
cobertura JaCoCo.

Al activar el perfil `dev`, la API inicializa granjas y puntos ficticios en una
base de desarrollo vacía. Para crear usuarios de evaluación, usa una cuenta
administradora autorizada. La ruta de registro comprueba el rol de quien crea la
cuenta y el acceso a las granjas asignadas. Para desplegar, usa una base nueva o
una copia autorizada con las migraciones validadas.

## Ejecutar desde IntelliJ o Maven

En IntelliJ, importa el proyecto como Maven y ejecuta
`MedicionCloroApiApplication`. También puedes iniciar la API desde PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`. OpenAPI y Swagger UI:

- `http://localhost:8080/swagger-ui/index.html`
- `http://localhost:8080/v3/api-docs`

Configura `JWT_SECRET` como una clave Base64 de al menos 256 bits para mantener
válidos los tokens entre reinicios. Sin esa variable, el perfil de desarrollo
genera una clave efímera y los tokens expiran al reiniciar.

## Autenticación

- `GET /api/v1/auth/granjas`: lista las granjas para el formulario de registro.
- `POST /api/v1/auth/registro`: crea un operario o auditor y devuelve un JWT.
- `POST /api/v1/auth/login`: inicia sesión y devuelve un JWT.
- `GET /api/v1/usuarios/perfil`: consulta el perfil de la sesión autenticada.
- `PUT /api/v1/usuarios/perfil`: actualiza el nombre y la dirección con los campos
  `nombre` y `direccion` del cuerpo JSON.
- `POST /api/v1/usuarios/perfil/codigo-recuperacion`: genera un código de un solo
  uso después de verificar la contraseña actual con el campo `clave`.
- `POST /api/v1/auth/recuperar-clave`: recibe `correo`, `codigo` y `claveNueva`.
  Al completarse, consume el código e invalida los JWT emitidos antes del cambio.

Ejemplo de registro:

```json
{
  "nombre": "Nombre",
  "correo": "persona@example.com",
  "direccion": "Dirección",
  "clave": "ClaveSegura123",
  "rol": "OPERARIO",
  "granjasIds": [1]
}
```

Envía el token en el encabezado `Authorization: Bearer <token>` para acceder a
los endpoints protegidos. Swagger UI permite ingresarlo con **Authorize**.

Para reintentar `POST /api/v1/mediciones` después de una interrupción, el cliente
puede enviar un UUID en el encabezado `Idempotency-Key` y conservarlo al
reenviar la misma solicitud. La API devuelve la medición existente para la
misma cuenta y punto. Si se reutiliza la clave con otro valor para ese punto,
responde con HTTP 409.

Editar o eliminar mediciones recalcula el nivel actual según la última
medición del punto. La API devuelve HTTP 409 para editar o eliminar una
medición asociada a una alerta.

## Endpoints

| Método | Ruta | Acción |
|---|---|---|
| GET | `/api/v1/granjas` | Granjas asignadas al usuario |
| GET | `/api/v1/puntos` | Listar puntos de sus granjas |
| GET | `/api/v1/puntos/{id}` | Obtener un punto autorizado |
| POST | `/api/v1/puntos` | Crear punto (JEFATURA) |
| PUT | `/api/v1/puntos/{id}` | Actualizar punto (JEFATURA) |
| DELETE | `/api/v1/puntos/{id}` | Eliminar punto sin mediciones (JEFATURA) |
| GET | `/api/v1/mediciones` | Listar mediciones propias; acepta `?puntoId={id}` |
| GET | `/api/v1/mediciones/{id}` | Obtener medición autorizada |
| POST | `/api/v1/mediciones` | Registrar medición y actualizar alerta |
| PUT | `/api/v1/mediciones/{id}` | Actualizar medición (SUPERVISOR/JEFATURA) |
| DELETE | `/api/v1/mediciones/{id}` | Eliminar medición (JEFATURA) |
| GET | `/api/v1/alertas` | Listar alertas de sus granjas |
| GET | `/api/v1/alertas/{id}` | Obtener alerta autorizada |
| PUT | `/api/v1/alertas/{id}/cerrar` | Cerrar alerta (SUPERVISOR/JEFATURA) |
| GET | `/api/v1/alertas/{id}/acciones` | Listar acciones correctivas |
| POST | `/api/v1/alertas/{id}/acciones` | Registrar acción correctiva |

La implementación de Clientes usada en la parcial 3 se conserva como referencia
en `docs/referencia/parcial-3-clientes/`; no forma parte de la API activa.

El registro de acciones acepta opcionalmente `clientRequestId` para hacer
idempotentes los reintentos de sincronización móvil. La descripción,
responsable y fecha se guardan en la API; las fotografías de evidencia siguen
siendo locales en Android.

Una medición fuera del rango normal crea o actualiza la alerta abierta del punto.
Para cerrar una alerta, esta debe tener al menos una acción y el punto debe
contar con una medición posterior dentro del rango normal.

Las reglas de rango se validan al crear o actualizar un punto y usan los valores
predeterminados `2.0 < 3.0 < 5.0 < 6.0 mg/L`. `fechaHora` en una medición es
opcional; al omitirla se usa la fecha y hora actuales. Los errores se devuelven
con una estructura JSON común.

## Pruebas y cobertura

```powershell
.\mvnw.cmd clean verify
```

Las pruebas usan H2 aislado y no requieren Docker ni MySQL. JaCoCo genera el
reporte en `target/site/jacoco/index.html` y `verify` falla si la cobertura de
líneas es inferior al 80 %.

## Verificación local registrada

`mvnw.cmd -B -o verify` aprobó 22 pruebas con H2 y el umbral de JaCoCo de
80 %. El reporte cubrió 723 de 791 líneas (91,40 %). La verificación con
MySQL 8.4.13 comprobó el arranque de ambos backends y el acceso a los datos
ficticios tras repetir V1–V6 sobre una copia del esquema original. Consulta
los [resultados de la migración](docs/compatibilidad-mysql-mariadb.md#resultados-verificados).

Las correcciones y eliminaciones conservan revisiones consultables por API. Ver [revisiones de mediciones](docs/medicion-revisiones.md).
