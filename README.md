# Plataforma de alquiler de viviendas

Proyecto desarrollado para el laboratorio de Ingeniería del Software II (curso 2026-2027)

## Equipo

Empresa: Software-Solutions

Integrantes:

- Andrés Alejandro Rojas Cardona
- Mario Sierra Iniesta
- Miguel Romo Serrano
- Pablo Calderon Bermejo
- Aitor Vadillo Sanchez

Portavoz:

- Andrés Alejandro Rojas Cardona

## Objetivo

Desarrollar una plataforma para la gestión de alquiler de viviendas siguiendo un proceso iterativo e incremental de ingeniería del software

## Funcionalidades

- **Registro e inicio de sesión** con perfil de inquilino o de propietario.
- **Perfil de usuario** (`/perfil`), con aviso al confirmar una reserva.
- **Publicación de inmuebles** con fotografías (solo propietarios).
- **Reserva de inmuebles** (solo inquilinos), en tres pasos:
  1. Elegir fechas y política de cancelación (`/reservar/{id}`).
  2. Revisar el total y rellenar los datos de la tarjeta (`/reservar/pago`).
  3. Confirmar la reserva (`/reservar/confirmar`).
- **Pago simulado:** se comprueba el formato de la tarjeta (titular, 13 a 19 dígitos, CVV de 3 o 4 dígitos y caducidad)
- **Reglas de reserva:** la entrada no puede estar en el pasado, la salida debe ser posterior a la entrada y no se admiten fechas que se solapen con otra reserva activa del mismo inmueble.

## Tecnologías

- Java 17
- Spring Boot (Web MVC, Data JPA, Security, Thymeleaf)
- H2 como base de datos
- Maven (wrapper incluido)
- JUnit y Mockito para las pruebas
- JaCoCo y SonarQube para cobertura y calidad
- Tailwind CSS para los estilos

Las dependencias están explicadas en `dependencies.md`.


## Estado

Sprint 0 - Preparación y planificación
Sprint 1 - Desarrollo de las primeras parte de la 1º Issue
Sprint 2 - Finalización de la 1º Issue y comienzo del desarollo de las siguientes

## Construcción y ejecución

Requisitos:

- Java 17

Comandos:
.\mvnw.cmd clean
.\mvnw.cmd test
.\mvnw.cmd package
.\mvnw.cmd verify
.\mvnw.cmd spring-boot:run

URL local:
http://localhost:8080

## Pruebas y calidad

- Las pruebas están en `src/test/java` y no necesitan base de datos, salvo `RentalPlatformApplicationTests`, que arranca la aplicación completa y por eso necesita el `.env`.
- El informe de cobertura de JaCoCo se genera con `./mvnw clean verify` en `target/site/jacoco/index.html`.
- El análisis de SonarQube se lanza con `./mvnw clean verify sonar:sonar`. 
- Plan de pruebas: `docs/testing/TEST_PLAN.md`. Plan de calidad: `docs/quality/quality-plan.md`.

## Usuarios de prueba

Mientras el proyecto está en desarrollo se crean al arrancar dos usuarios de demostración: `renter` / `renter` (inquilino) y `owner` / `owner` (propietario). Son temporales y deben retirarse o limitarse a un perfil de desarrollo antes de cualquier despliegue.

## Documentación del proyecto

La documentación viva del proyecto se mantiene en:

- `docs/technical/`: base técnica.
- `docs/testing/`: plan de pruebas.
- `docs/quality/`: plan de calidad.
- `docs/diagrams/`: diagramas y modelos.
- `docs/decisions/`: decisiones relevantes.
- `docs/ai/`: uso de la IA y fichas de los hitos.
- `docs/Front-End/`: explicación del desarrollo del frontend.
- `docs/planificacion/`: documentación de las reuniones de los hitos.
