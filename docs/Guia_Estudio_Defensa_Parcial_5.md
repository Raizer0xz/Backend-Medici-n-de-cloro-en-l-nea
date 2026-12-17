# Guía de estudio — Defensa Evaluación Parcial 5

**Proyecto:** Medición de cloro en línea
**Asignatura:** DSY1105
**Presentación:** individual, presencial, hasta 15 minutos

Esta guía resume la implementación actual de la app Android y la API. Úsala
para estudiar y practicar antes de la evaluación. La pauta indica que no se
puede usar IA ni material de apoyo durante la defensa.

## Lo esencial que debo explicar con honestidad

- La solución tiene una app Android y **una API REST Spring Boot modular**. El
  backend está organizado por dominios, pero en el repositorio disponible es
  una aplicación Spring Boot; no son varios microservicios desplegados por
  separado.
- Retrofit está configurado para consumir **nuestro propio backend**. La app
  conserva datos localmente y puede guardar mediciones sin conexión, pero eso
  no significa que cada registro local ya esté guardado en el servidor.
- Android autentica primero contra las cuentas locales y después intenta
  validar la cuenta en el backend. El registro remoto actual requiere
  autorización administrativa; no debo afirmar que el formulario móvil crea
  una cuenta remota si no verifiqué esa respuesta en Swagger.
- Las acciones correctivas y los cierres de alertas se encolan localmente y se
  sincronizan con el backend cuando existe una sesión válida y conectividad.
  Las fotografías siguen siendo locales en Android.
- La app implementa notificaciones locales al detectar mediciones fuera de
  rango. No son notificaciones push enviadas por el servidor.
- El backend define seis roles (`OPERARIO`, `SUPERVISOR`, `JEFATURA`, `AUDITOR`,
  `ADMINISTRADOR` y `ADMINISTRADOR_PLATAFORMA`), pero Android solo modela
  `OPERARIO`, `SUPERVISOR` y `JEFATURA`. Los cuatro roles diferenciados todavía
  no están representados de punta a punta en la app.
- El backend ofrece consulta/edición de perfil y endpoints relacionados con
  cambio de clave, pero Android no los consume todavía. El código de cambio
  actual requiere sesión y contraseña vigente; no se envía por correo y no
  equivale a recuperar una cuenta olvidada.
- La interfaz usa Jetpack Compose y Material 3. La paleta propia sigue siendo
  la morada de plantilla y la animación visible confirmada es la entrada de
  mensajes de validación; no hay una transición animada general entre pantallas
  en el código revisado.
- La app tiene tablas y pruebas Room, pero el repositorio principal
  (`LocalCloroRepository`) usa `CloroLocalDatabase`, un helper SQLite. Explicar
  esta diferencia con precisión, sin decir que todas las operaciones usan Room.
- Existe una APK de **debug** en
  `app/build/outputs/apk/debug/app-debug.apk`. No encontré una APK release
  firmada ni una configuración de firma release en el proyecto; no debo decir
  que esa entrega release ya está lista.

## Estado real revisado para esta guía

| Requisito | Lo que existe en el código revisado | Cómo explicarlo |
|---|---|---|
| Backend y API | Spring Boot, REST, JPA, MariaDB y JWT | Es una API propia organizada por dominios, no varios microservicios. |
| Roles | Seis roles en el backend y tres en Android | La app aún no cubre `AUDITOR` ni los dos roles administrativos de plataforma. |
| Registro e inicio de sesión | Formularios y cuentas locales; Retrofit intenta la conexión remota | El endpoint de registro del backend está restringido a administración. Verificar el login remoto con token antes de afirmar que funciona. |
| Perfil | Android muestra nombre, correo, dirección, rol y granjas | La API sí ofrece `GET` y `PUT` de perfil, pero la pantalla móvil no edita esos datos. |
| Contraseña olvidada | Hay endpoints backend relacionados con código y cambio de clave | No existe envío de correo ni flujo de recuperación móvil; no presentarlo como recuperación completa. |
| Persistencia | SQLite local; backend MariaDB; Room está declarado y tiene pruebas/migración | Explicar qué se guarda en cada lado y qué operaciones todavía usan el helper SQLite. |
| Sincronización | WorkManager programa reintentos de mediciones cuando hay token y red | Revisar el estado pendiente y la respuesta del servidor; estar conectado no demuestra que ya se sincronizó. |
| Visuales y animaciones | Compose y Material 3; tema morado de plantilla y animación de errores | Las mejoras del compañero solo deben mostrarse si están presentes en la rama/proyecto que se ejecuta. |

Esta tabla describe el código disponible en los repositorios revisados, no
promesas de trabajo futuro. Antes de defender una característica, abrir el
archivo correspondiente y comprobarla en la app o API.

## Ruta de 15 minutos

| Tiempo | Qué mostrar y explicar |
|---|---|
| 0–2 min | Iniciar la API y abrir la app. Comprobar navegación y conexión. |
| 2–4 min | Entorno, dependencias y separación entre Android y backend. |
| 4–7 min | MVVM, paquetes, repositorios y persistencia local/remota. |
| 7–9 min | Entidades, reglas de cloro y endpoints principales. |
| 9–11 min | Ejecutar una prueba unitaria y explicar su propósito. |
| 11–12 min | APK disponible y diferencia entre debug y release firmada. |
| 12–13 min | Mostrar evidencia real de GitHub y Trello. |
| 13–15 min | Realizar el cambio funcional que solicite el docente y verificarlo. |

**Prioridad:** probar la API, el emulador/teléfono y el flujo de login antes de
la evaluación. La pauta advierte que si el proyecto no funciona al comenzar,
los criterios posteriores pueden verse afectados.

## Preparación y ejecución

### Backend

Requisitos: JDK 21 y MySQL de XAMPP. La configuración local usa el usuario
`root` sin contraseña y crea `medicion_cloro_db` si no existe.

1. Abrir XAMPP e iniciar **MySQL** (puerto `3306`).
2. En PowerShell:

   ```powershell
   cd C:\Users\Raizer\Desktop\Backend-Medici-n-de-cloro-en-l-nea
   .\mvnw.cmd spring-boot:run
   ```

3. Esperar el mensaje de inicio y revisar:
   - API: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui/index.html`
   - OpenAPI: `http://localhost:8080/v3/api-docs`

El perfil `dev` carga tres granjas y doce puntos de demostración, pero no crea
usuarios ni contraseñas de demostración. Usa una cuenta creada y autorizada
para el backend. En el código actual `POST /api/v1/auth/registro` requiere un
token de `JEFATURA`, `ADMINISTRADOR` o `ADMINISTRADOR_PLATAFORMA`; no es un
registro público.

### Android

1. Abrir `C:\Users\Raizer\StudioProjects\Medicion-de-cloro-en-linea` en Android Studio.
2. Esperar la sincronización de Gradle y seleccionar un emulador o teléfono.
3. Ejecutar la configuración `app`.

El emulador Android usa por defecto `http://10.0.2.2:8080/` para alcanzar el
backend en el computador. En un teléfono físico conectado a la misma red Wi-Fi,
configurar la IP LAN del computador en
`%USERPROFILE%\.gradle\gradle.properties`:

```properties
API_BASE_URL=http://192.168.1.100:8080/
```

La IP es solo un ejemplo: reemplazarla por la del computador, revisar el
firewall y recompilar. El tráfico HTTP sin cifrar se habilita para debug; una
publicación real debe usar HTTPS.

### Prueba funcional rápida

1. Confirmar que la API está activa y que Swagger carga.
2. Registrar un operario en la app; las granjas locales y remotas deben poder
   asociarse por nombre.
3. Iniciar sesión y abrir Puntos, Historial y Alertas.
4. Registrar una medición normal y otra fuera de rango, para crear una alerta
   nueva que no sea solo un dato precargado localmente.
5. Comprobar el estado calculado y la notificación local (con permiso concedido).
6. Registrar una acción correctiva y esperar a que WorkManager sincronice los
   cambios; revisar en Swagger `GET /api/v1/alertas/{id}/acciones`.
7. Con una cuenta backend `SUPERVISOR` o `JEFATURA`, registrar una medición
   posterior normal y cerrar la alerta; verificar su estado en la API.

La sincronización usa WorkManager cuando hay conexión. La app relaciona granjas
por nombre y puntos por granja/código. Para enlazar una acción local con la API,
la alerta debe provenir de una medición que ya se sincronizó; las alertas
precargadas solo en el dispositivo no existen necesariamente en el backend. Si
el backend no está disponible, algunas operaciones locales siguen funcionando;
eso no demuestra que la sincronización remota haya ocurrido. Revisar el estado
de sincronización antes de afirmar que los datos llegaron al servidor.

## Arquitectura: explicación breve

### Android — MVVM y capas

- **UI:** pantallas Jetpack Compose en `ui/screens`, junto con navegación
  declarada en `navigation`.
- **ViewModels:** mantienen estado observable (`StateFlow`) y procesan acciones
  de pantalla, por ejemplo `UsuarioViewModel`, `HistorialViewModel` y
  `AlertasViewModel`.
- **Dominio:** modelos y reglas de cloro en `domain/model`, como
  `RangoCloro`, `calcularEstado` y `calcularDireccion`.
- **Datos:** repositorios, SQLite/Room y cliente Retrofit.
  `LocalCloroRepository` lee/escribe datos locales y coordina operaciones
  remotas; `CloroApi` declara las rutas HTTP.

Una respuesta oral posible:

> “La pantalla observa el estado del ViewModel. El ViewModel coordina la acción
> y delega el acceso a datos al repositorio. El repositorio consulta SQLite/Room
> para que la app funcione offline y usa Retrofit cuando corresponde
> sincronizar con la API.”

No presentar el diseño como una separación perfecta: algunos ViewModels crean
`LocalCloroRepository` directamente. La solución combina Room con el helper
SQLite local; `CloroRoomDatabase` declara granjas, puntos, mediciones y alertas,
mientras parte de las operaciones y las acciones/fotos pasan por
`CloroLocalDatabase`.

### Backend — responsabilidades por paquete

- `usuario`: usuarios, registro, login, JWT y autorización.
- `granja`: granjas y acceso de usuarios.
- `punto`: puntos y rangos de cloro configurables.
- `medicion`: registro, clasificación y consulta de mediciones.
- `alerta`: alertas y acciones correctivas.
- `common`: errores JSON y excepciones compartidas.
- `config`: seguridad, OpenAPI y datos de demostración.

El flujo general es **Controller → Service → Repository → Entity/DB**. Los
controladores exponen HTTP; los servicios aplican reglas; los repositorios
persisten con Spring Data JPA; las entidades representan tablas. Los DTO de
request/response separan el contrato HTTP de las entidades internas.

## Datos y reglas de negocio

Entidades principales del backend: `Usuario`, `Granja`, `Punto`, `Medicion`,
`Alerta` y `Accion`. Un usuario puede pertenecer a varias granjas; los puntos
pertenecen a una granja y las mediciones/alertas se asocian a puntos. Las
acciones se asocian a alertas.

El backend persiste en MySQL usando JPA/Hibernate. Android mantiene una copia
local en SQLite y Room, incluyendo datos de puntos, mediciones y alertas para
consultas sin conexión. Las mediciones y acciones pendientes, además de los
cierres locales, se envían al recuperar conectividad; las fotografías no se
suben al backend.

Rango predeterminado de ejemplo (mg/L):

| Nivel | Clasificación |
|---|---|
| Menor que 2.0 o mayor que 6.0 | `CRITICO` |
| Desde 2.0 hasta antes de 3.0, o mayor que 5.0 hasta 6.0 | `ADVERTENCIA` |
| Desde 3.0 hasta 5.0, inclusive | `NORMAL` |

Los límites pueden configurarse por punto en el backend. Una medición fuera del
rango normal crea o actualiza la alerta abierta de ese punto. Para cerrar una
alerta en el backend se exige una acción correctiva y una medición posterior
normal; la API restringe el cierre a supervisión/jefatura.

## API y Retrofit

Endpoints clave que puedo explicar:

| Método | Ruta | Uso |
|---|---|---|
| `GET` | `/api/v1/auth/granjas` | Granjas disponibles para registro |
| `POST` | `/api/v1/auth/registro` | Crear cuenta operario y obtener JWT |
| `POST` | `/api/v1/auth/login` | Autenticar y obtener JWT |
| `GET` | `/api/v1/granjas` | Granjas asignadas al usuario |
| `GET` | `/api/v1/puntos` | Consultar puntos autorizados |
| `POST` | `/api/v1/mediciones` | Registrar una medición |
| `GET` | `/api/v1/mediciones` | Consultar mediciones propias |
| `GET` | `/api/v1/alertas` | Consultar alertas autorizadas |
| `POST` | `/api/v1/alertas/{id}/acciones` | Registrar acción correctiva en la API |
| `PUT` | `/api/v1/alertas/{id}/cerrar` | Cerrar alerta si cumple las reglas |

Las rutas protegidas requieren `Authorization: Bearer <JWT>`. El filtro JWT
identifica al usuario; Spring Security verifica autenticación y roles. La
contraseña se guarda con BCrypt, no como texto plano. Los errores REST se
normalizan a una respuesta JSON común.

**Cómo responder sobre API externa:**

> “Retrofit es el cliente HTTP que serializa solicitudes y respuestas. En este
> proyecto lo usamos para consumir nuestra API Spring Boot, no una API externa
> de un tercero. Una API externa pertenece/está operada por otro proveedor;
> nuestro backend es un servicio propio que controlamos. Ambos pueden usar
> HTTP/JSON, pero cambian el dueño, contrato, disponibilidad y credenciales.”

No decir que Retrofit por sí solo es una API, ni que tenemos un tercero integrado
si no se puede mostrar en el código.

## Pruebas: qué ejecutar y qué demuestra

### Backend

Desde `C:\Users\omar_\Desktop\medicion-cloro-api`:

```powershell
.\mvnw.cmd clean verify
```

La suite tiene diez pruebas de integración con Spring Boot y MockMvc. Usa H2
aislado, por lo que no necesita MySQL/XAMPP. Comprueba, entre otros casos,
operaciones CRUD, clasificación de mediciones, alertas/acciones, autorización,
validación y login inválido. JaCoCo crea
`target/site/jacoco/index.html` y `verify` exige al menos 80 % de cobertura de
líneas.

Si preguntan por “prueba unitaria”, aclarar que esta suite backend es de
integración: levanta el contexto Spring y simula peticiones HTTP con MockMvc;
no levanta un servidor de red real ni se conecta a MySQL. Para mostrar una
prueba unitaria pura, usar una de Android.

### Android

Desde `C:\Users\omar_\Medicion-de-cloro-en-linea`:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Por ejemplo, `CloroReglasTest` comprueba los límites de clasificación y la
dirección de desviación; `ValidacionUsuarioTest` comprueba formularios válidos,
campos requeridos y errores. Son pruebas JVM locales.

Con emulador o dispositivo conectado:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

Las instrumentadas ejercitan código Android real, por ejemplo operaciones del
DAO Room y migraciones de base de datos. No afirmar que se ejecutaron ahora:
hay que correr el comando en el equipo y mostrar el resultado verde.

**Respuesta corta sobre calidad:**

> “Las pruebas fijan el comportamiento esperado y detectan regresiones. Las
> unitarias aíslan reglas como los límites del cloro; las instrumentadas
> comprueban integración con Android/Room; y MockMvc valida el contrato HTTP y
> la seguridad del backend.”

## APK: qué mostrar

La APK que se encontró es la variante debug:

```powershell
.\gradlew.bat :app:assembleDebug
```

Ruta generada: `app\build\outputs\apk\debug\app-debug.apk`. Android firma
automáticamente debug con la clave de depuración local; esto no equivale a una
APK release firmada para distribución.

Si la pauta exige una release firmada, generarla antes de la evaluación desde
Android Studio: **Build → Generate Signed Bundle / APK → APK → release**,
seleccionar o crear una keystore y conservarla de forma segura. No subir la
keystore, contraseñas ni secretos a Git. Confirmar que el archivo resultante
instala y abre en un dispositivo. No presentar el APK debug como si fuera el
release firmado.

## GitHub y Trello: evidencia que debo preparar

- Abrir los repositorios de Android y backend y mostrar rama, historial y
  commits reales relacionados con el trabajo.
- En terminal se puede revisar el historial con:

  ```powershell
  git log --oneline --graph --all
  git shortlog -sne
  ```

- Abrir el tablero Trello real y mostrar tarjetas asignadas, estados y tareas
  cerradas. No afirmar participación ni tareas que no aparezcan en la evidencia.
- La autoría de una entrega común no demuestra por sí sola el aporte individual:
  poder explicar una decisión técnica y navegar a los archivos que se trabajaron.

## Modificación funcional en vivo

Este criterio vale **40 %** según la rúbrica; practicarlo antes y reservar
tiempo para probar el resultado. Cuando el docente indique el cambio:

1. Repetir el requisito en una frase y elegir el archivo responsable.
2. Hacer el cambio mínimo en la capa correcta: regla de dominio, validación,
   ViewModel/UI o servicio backend.
3. Añadir/ajustar una prueba para el caso modificado cuando sea posible.
4. Ejecutar la prueba enfocada y mostrar el efecto en la app o API.
5. Explicar qué comportamiento cambió y qué capas/consumidores podrían verse
   afectados.

Una modificación para ensayar es endurecer una validación de medición (por
ejemplo, rechazar un nivel negativo) y demostrarla con prueba de límite y
mensaje visible. Si se hace en el código, mantener coherencia entre validación
local Android y endpoint backend; no afirmar integración si solo se cambió una
de las dos capas.

## Preguntas probables — respuestas de práctica

**¿Qué patrón usa Android?**
MVVM: Compose presenta el estado, el ViewModel mantiene estado/eventos y el
repositorio abstrae el acceso local/remoto.

**¿Por qué guardar local y remoto?**
Para permitir consultas y registro local sin conexión; el trabajador de
WorkManager intenta sincronizar mediciones pendientes cuando hay red.

**¿Qué ocurre con una medición fuera de rango?**
Se calcula estado/dirección, se guarda localmente, se programa sincronización
si hay token/conexión, y se puede mostrar alerta/notificación local. En backend,
el servicio crea o actualiza la alerta del punto.

**¿Cómo se protege la API?**
JWT Bearer sin sesión de servidor, filtro de autenticación y roles; acceso
filtrado por granjas del usuario. La contraseña se compara usando BCrypt.

**¿Qué diferencia hay entre `401` y `403`?**
`401` indica que falta autenticación válida; `403`, que el usuario autenticado
no tiene permiso para esa operación/recurso.

**¿Cómo se comprueba cerrar una alerta?**
Debe existir una acción correctiva y una medición posterior dentro del rango
normal; además el rol debe permitir el cierre.

**¿La acción y su foto se sincronizan?**
La descripción de la acción y el cierre de la alerta se sincronizan cuando hay
conexión y una sesión backend válida. La fotografía queda local en el teléfono.

**¿Qué no debo afirmar?**
Que hay varios microservicios independientes; que Retrofit consume una API
tercera; que todas las acciones/fotos se sincronizan; que el login siempre
requiere conexión; que el APK debug es release; o que una prueba pasó sin
haberla ejecutado y mostrado.

## Archivos de referencia para repasar

**Backend**

- `src/main/java/com/example/medicion_cloro_api/usuario/Usuario.java`
- `src/main/java/com/example/medicion_cloro_api/usuario/AuthService.java`
- `src/main/java/com/example/medicion_cloro_api/config/SecurityConfig.java`
- `src/main/java/com/example/medicion_cloro_api/medicion/MedicionService.java`
- `src/test/java/com/example/medicion_cloro_api/MedicionCloroApiApplicationTests.java`
- `README.md`

**Android** (en `C:\Users\omar_\Medicion-de-cloro-en-linea`)

- `app/src/main/java/com/example/medicindecloroenlnea/data/remote/CloroApi.kt`
- `app/src/main/java/com/example/medicindecloroenlnea/data/remote/CloroSyncWorker.kt`
- `app/src/main/java/com/example/medicindecloroenlnea/data/repository/LocalCloroRepository.kt`
- `app/src/main/java/com/example/medicindecloroenlnea/data/local/room/CloroRoomDatabase.kt`
- `app/src/main/java/com/example/medicindecloroenlnea/domain/model/Modelos.kt`
- `app/src/test/java/com/example/medicindecloroenlnea/CloroReglasTest.kt`
- `app/src/test/java/com/example/medicindecloroenlnea/ValidacionUsuarioTest.kt`
- `app/build.gradle.kts`

## Checklist antes de entrar

- [ ] Cargar teléfono/emulador y probar la navegación.
- [ ] Iniciar MySQL y el backend; revisar Swagger.
- [ ] Confirmar `API_BASE_URL` y conectividad del dispositivo.
- [ ] Probar registro/login con una cuenta de prueba propia.
- [ ] Ejecutar una prueba unitaria y saber explicar qué afirma.
- [ ] Tener a mano el APK correcto y no confundir debug con release.
- [ ] Abrir GitHub y Trello con evidencia verificable.
- [ ] Ensayar una modificación funcional pequeña y su prueba.
- [ ] Practicar la explicación sin leer esta guía durante la defensa.
