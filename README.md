# Proyecto Final INF514 - ORM y CRUD sobre Sakila (JDBC)

Autor: Fabian Figueroa

Matricula: 100542657 

Universidad Autónoma de Santo Domingo - Leng. de Programación II

## Qué incluye
- Menú de consola: CRUD de las 15 tablas, renta y devolución de películas,
  validador de datos (regex) y reportes.
- Reportes y estadísticas con exportación a CSV y JSON (carpeta `reportes/`,
  creada junto al JAR).
- Aging de cuentas por cobrar: rentas sin devolver por rangos de antigüedad.
- Eliminar clientes y empleados los marca como inactivos; el resto de las tablas
  se borra de verdad.

## Estructura (paquete com.sakila)
- `models`: entidades (padre abstracto `Entity`).
- `data`: `iDatapost`, `DataContext` (padre abstracto) y sus hijos finales.
- `controllers`: reglas de negocio (capa C del MVC).
- `view`: consola (capa V del MVC).
- `reports`: reportes, estadísticas y exportación.
- `otros`: validadores con expresiones regulares.

## Documentación
- Javadoc: carpeta `docs/index.html`.
- UML: carpeta `UML/`.
- Jar: carpeta `dist/`.