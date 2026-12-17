# Medición de cloro API

API REST con Spring Boot 4.2, Java 21 y MySQL para usuarios, granjas, puntos de
medición, mediciones, alertas y acciones correctivas.

## Requisitos

- Java 21
- XAMPP con MySQL

## MySQL con XAMPP

1. Inicia **MySQL** desde el panel de XAMPP para escuchar en el puerto `3306`.
2. Inicia **Apache** si usarás phpMyAdmin.

La aplicación se conecta como `root` sin contraseña y crea `medicion_cloro_db`
si no existe. No se requiere Docker. La configuracion permite reemplazar la URL,
el usuario y la contrasena mediante `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`.

Para esquemas MariaDB anteriores a la version de entrega, revisa y ejecuta
`src/main/resources/db/migration/V1__alinear_esquema_medicion_cloro.sql` despues
de crear un respaldo. Agrega las columnas de idempotencia y recuperacion sin
eliminar registros. No la ejecutes contra una base compartida sin respaldo.

En XAMPP, el perfil local actualiza el esquema con Hibernate. Para comprobar
que el esquema ya esta alineado, inicia la API y revisa que el log de Hibernate
no informe columnas ausentes. La suite de tests usa H2, independiente de MySQL.

Al usar el perfil `dev` (predeterminado), la API crea tres granjas y doce
puntos de demostración si aún no existen. No crea usuarios ni contraseñas de
demostración. El registro público permite crear cuentas `OPERARIO` y `AUDITOR`; la
asignación de `SUPERVISOR` o `JEFATURA` debe hacerse de forma administrativa.

Para preparar una cuenta de prueba en tu MySQL local, registra primero la
cuenta con una granja y actualiza su rol desde una sesión administrativa de la
base de datos. Por ejemplo:

```sql
UPDATE usuarios SET rol = 'JEFATURA' WHERE correo = 'jefatura@example.com';
```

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

## Verificacion local registrada

El 17 de diciembre de 2026 se integraron en `entrega/original-pc` las pruebas y
los cambios de la API de `qa/validacion-integral-2026-12-17` (`d692e0f`).
Con Java 21, `.\mvnw.cmd -B verify` aprobó 57 de 57 pruebas sin omisiones.
JaCoCo midió **928 de 976 líneas (95,08 %)** y 336 de 484 ramas (69,42 %).
La suite incluye autenticación, permisos por empresa, perfil, historial de
revisiones, alertas y reintentos de acciones correctivas.

Se conserva el conector MariaDB de esta entrega. Los scripts V6 a V9 de
`src/main/resources/db/migration` incorporan idempotencia, datos de perfil,
destinatarios e historial de revisiones. La ejecución con H2 no valida la
migración de una instalación MariaDB existente. Prueba los scripts sobre
una copia de la base antes de actualizar una instalación con datos.
