# Cierre de pruebas backend — 17/12/2026

Base de integración backend: `1ea66c4` en `entrega/final-equipo-eft`.
Rama de revisión: `qa/cierre-pruebas-2026-12-17`.

## Hallazgo y corrección

Una prueba nueva de dos empresas reprodujo una asignación indebida de granjas de un usuario externo. Antes de corregirla, la API respondió 200 donde se esperaba 403. Se añadió la comprobación de que el usuario pertenece a la empresa seleccionada antes de actualizar sus granjas.

El rol de usuario es global. Se añadió una restricción para que un administrador de empresa que carece de acceso a alguna de las empresas del usuario no pueda cambiar ese rol global. El administrador de plataforma conserva su acceso autorizado. La prueba de integración comprueba el rechazo, la conservación del rol y la operación autorizada de plataforma.

## Resultados

- Maven `verify`: 30/30 pruebas, 0 fallos, 0 errores y 0 omitidas. Incluye dos pruebas nuevas de aislamiento entre empresas. La suite Maven utiliza H2.
- JaCoCo: 861/939 líneas (91,69 %) y 276/466 ramas (59,23 %). Se cumple el umbral de líneas configurado.
- En un servidor MySQL 8.4.13 temporal y aislado, se comprobaron los cuatro roles de examen, consultas, mediciones, reintento idempotente, conflicto, historial, alertas y permisos de registro.
- El ensayo SQL con datos sintéticos comprobó 880 mediciones históricas, 5 previas y 4 alertas. La segunda pasada no duplicó registros y el rollback dejó las 5 mediciones previas y 0 alertas en destino. Las migraciones V1–V8 se ejecutaron dos veces en otra copia sintética.
- No se accedió a las bases originales ni se certificó una importación de datos reales.

## Reproducción

Con JDK 21 desde la raíz:

```powershell
.\mvnw.cmd -B verify
```

La verificación MySQL descrita se ejecutó con una instancia temporal, datos ficticios y el JAR generado en esta rama. Para el entorno de entrega, mantener MySQL 8.4 y comprobar Docker y los servicios del equipo. MariaDB requiere su propio conector y URL y una validación independiente.

La revisión Android/PWA y sus resultados están en [la rama QA Android](https://github.com/Raizer0xz/Medicion-de-cloro-en-linea/tree/qa/cierre-pruebas-2026-12-17). Las pruebas automatizadas no sustituyen la defensa individual ni la verificación física.
