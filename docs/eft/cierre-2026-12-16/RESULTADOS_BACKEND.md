# Verificación automatizada del backend — DSY1105

Corte 16-12-2026. Copia de pruebas examinada en el workspace local, revisión base `ebb17b4`.

## Pruebas

`mvnw.cmd verify`: 26 casos aprobados; 0 fallos, 0 errores, 0 omitidos. Los XML Surefire/Failsafe se agregaron por suite desde la copia de pruebas. La rama de entrega revisada apuntaba a `ebb17b4aa93d5a344c52a7822ff08ce53af32aaa` antes de publicar este informe.

## JaCoCo

| Medida | Cubiertas / total | Cobertura |
|---|---:|---:|
| Líneas | 827 / 908 | 91,08 % |
| Instrucciones | 4.719 / 5.391 | 87,54 % |
| Ramas | 239 / 428 | 55,84 % |
| Métodos | 244 / 285 | 85,61 % |
| Complejidad | 295 / 499 | 59,12 % |

CSV/XML/index HTML JaCoCo generados en `target/site/jacoco` en la copia local; resumen auditable publicado como `jacoco-backend-resumen.json`.

## Alcance y limitaciones

La salida verifica la copia local cuya revisión base es `ebb17b4`; no prueba por sí sola el commit local posterior `d4e7103`. Docker y la API de localhost no estuvieron accesibles desde el sandbox, así que no se afirma una verificación de servicio en ejecución ni conciliación contra la base original. Las migraciones y restauración históricas se ensayaron sobre copias aisladas según la evidencia local previa. Ninguna base original se modificó.

Las pruebas backend automatizadas no son ensayos físicos. La comprobación de Wi-Fi, dispositivos, despliegue de API y restauración MySQL final queda pendiente hasta tener acceso autorizado al servicio y a la copia aislada.

## Ramas

El informe se publica únicamente en `entrega/omar-eft-2026-12-14`. `develop`, `main` y las ramas originales de Bastián no se tocaron.
