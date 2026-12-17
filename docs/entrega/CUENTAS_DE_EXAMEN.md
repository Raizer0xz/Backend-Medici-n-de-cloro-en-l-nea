# Cuentas de examen y acceso de demostración

El backend crea cuentas de evaluación únicamente con los perfiles Spring `dev,examen`, cuando la base de datos de ensayo está vacía de usuarios y empresas, y contiene las tres granjas de prueba. El inicializador no sobrescribe contraseñas ni agrega cuentas si ya existen usuarios o empresas. No uses bases de datos con información real.

## Cuentas iniciales

Las cuatro cuentas comparten la contraseña ficticia indicada al iniciar el backend mediante la variable `EXAMEN_CLAVE`:

| Correo | Rol | Uso en la demostración |
|---|---|---|
| `jefatura@example.com` | JEFATURA | Administración de puntos y cuentas, consulta y gestión de la aplicación. |
| `supervisor@example.com` | SUPERVISOR | Consulta y registro de mediciones, gestión de acciones correctivas y alertas. |
| `operario@example.com` | OPERARIO | Consulta y registro de mediciones dentro de las granjas asignadas. |
| `auditor@example.com` | AUDITOR | Consulta de datos; el backend rechaza operaciones de escritura. |

## Configurar la contraseña de examen

Al ejecutar `Iniciar-API.ps1` en el ZIP del kit, Windows solicita una clave ficticia de entre 12 y 72 caracteres ASCII. Esa entrada se usa como `EXAMEN_CLAVE` para las cuatro cuentas. La clave no está escrita en este repositorio ni debe agregarse a GitHub; compártela con el evaluador por separado cuando sea necesario.

El script usa una base local independiente llamada `cloro_examen`, activa `dev,examen` y escucha en el puerto 8080. Conserva abierta la ventana del backend durante la demostración. La guía Android indica cómo conectar el celular por USB mediante `adb reverse`.

## Evidencia de pruebas

- Suite backend: 27 pruebas aprobadas, cero fallidas.
- JaCoCo: 91,39 % de cobertura de líneas (849/929); el control configurado pasó.
- Reporte XML: `docs/cobertura/backend.xml`; resumen: `docs/cobertura/backend-resumen.md`.

Las pruebas de integración de desarrollo también incluyen cuentas temporales; sus credenciales no corresponden a las cuatro cuentas de examen descritas arriba.
