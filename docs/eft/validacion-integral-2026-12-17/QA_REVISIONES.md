# Pruebas de revisiones de mediciones

Proyecto de Omar Piña y Bastián Flores. Las ramas de entrega se mantienen intactas.

- Maven `verify` aprobó 31/31 pruebas. JaCoCo cubre 897/976 líneas (91,91 %) y 294/484 ramas (60,74 %).
- La prueba de integración registra una edición y una eliminación, consulta los valores anteriores y posteriores y verifica el usuario, los permisos por granja y la protección del punto con historial.
- V9 se ejecutó dos veces en esquemas aislados de MySQL 8.4.13 y MariaDB 11.8.9. En ambos se conservó el registro sintético. En MariaDB también se comprobó la edición y consulta de revisiones por API.
- La entrega común sigue configurada para MySQL. La prueba MariaDB cubre el flujo ensayado con su propio controlador JDBC.

[Revisiones y reproducción](../../medicion-revisiones.md)
