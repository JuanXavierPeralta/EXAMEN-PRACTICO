# LATAM Airlines - Sistema de Gestión de Reservas

## Descripción

Sistema informático desarrollado para la asignatura de Persistencia de Datos de la Universidad Politécnica Salesiana. Permite gestionar reservas aéreas mediante operaciones CRUD y consultas JPQL, utilizando un modelo de mapeo objeto-relacional (ORM).

## Tecnologías utilizadas

- Java
- Jakarta Persistence API (JPA)
- Hibernate ORM
- PostgreSQL
- Java Swing
- Apache NetBeans
- Maven

## Entidades del sistema

- Cliente
- Vuelo
- Reserva
- Pago
- Equipaje

## Funcionalidades

- Creación, búsqueda, actualización y eliminación de reservas.
- Gestión de relaciones entre entidades mediante JPA.
- Almacenamiento persistente de información en PostgreSQL.
- Consultas JPQL:
  - Reservas por destino.
  - Reservas por monto pagado.
  - Equipajes por peso.
- Filtrado, ordenamiento y paginación de resultados.
- Interfaz gráfica desarrollada con Java Swing.

## Estructura del proyecto

- `entities`: Entidades y relaciones JPA.
- `dao`: Operaciones de persistencia y consultas JPQL.
- `views`: Interfaces gráficas del sistema.
- `persistence.xml`: Configuración de persistencia.
- `pom.xml`: Gestión de dependencias Maven.

## Ejecución

1. Crear la base de datos `bd_LatamAirlines` en PostgreSQL.
2. Configurar las credenciales en `persistence.xml`.
3. Abrir el proyecto en Apache NetBeans.
4. Cargar las dependencias de Maven.
5. Ejecutar la clase `Main`.

## Información académica

- **Universidad:** Universidad Politécnica Salesiana
- **Carrera:** Ingeniería de Software
- **Asignatura:** Persistencia de Datos
- **Docente:** Patsy Malena Prieto Vélez
- **Estudiante:** Juan Xavier Peralta León
- **Periodo:** 69
- **Actividad:** Examen Práctico
