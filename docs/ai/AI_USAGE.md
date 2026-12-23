# Registro de uso de IA

Este documento recoge los usos relevantes de inteligencia artificial realizados durante el proyecto.

## Principio

- La IA puede proponer, pero el equipo decide.
- Todo cambio debe ser comprendido y revisado.
- Las propuestas deben verificarse mediante las herramientas correspondientes.
- No se integrará código generado por IA sin revisión humana.

## Hito 1 - Desarrollo funcional

### Cambio en los nombres del campo del formulario
 - Le he pedido al agente de IA que cambia el campo de **"name"** y **"id"** del acrhivo Formulary.html para que coincidan con el nombre de los atributos de la clase Property.java del directorio **domain/**

### Ayuda en la creacion y configuracion de la clae SecurityConfig
 - Se ha añadido la dependencia de SpringSecurity para ayudar a auntenticar e identificar el usuario una vez loggeado y de esta manera poder asociar la creacion de la vivenda con el ID del usuario en concreto.
 - Ayuda además añadiendo una seguridad obligando a que el usuaio tenga ciertos permisos/roles para poder acceder a ciertas rutas

### Ayuda en la creacion y configuracion de la clase CustomUserDetailsService
 - Se ha creado una nueva clase Service que ayudará a SecurityConfig a identificar al usuario, buscando en este caso el id del user usando el email pedido durante el inicio de sesion y verificar los permisos/roles del usuario 

### Creado un override del metodo Crear en la clase PropertyService
 - Se le ha pedido que hiciera un override al metodo crear() en PropertyService para que aceptara un email en vez de ID

### Creada una plantilla acerca de la reunion del cierre del Hito-1
 - Se ha usado al agente para la creacion de una plantilla en un **.md** que deje reflejado de alguna manera el estado en el que se cerro la última reunion del equipo previa a la Entrega Intermedia

### Se ha pedido ayuda para que implemente un método para recoger las fotos del frontend
- Se ha usado el agente para terminar de recoger las fotos del form y solucionar problemas, creados la sobrecarga del constructor `crear()` y los métodos `imageExtension()` y `deleteUploadedFiles()`.

### Se ha pedido a la ia que cree todo el front end del home,
- Se le pasó un esquema de código de como se quería la página con un carrusel en medio y se le pasos la issue #33. 
  Se decidió implementar ia en este proceso debido a que no es una funcionalidad muy importante y si está bien definida la issue no hay problemas a la hora de que la ia la haga. La documentación de lo que
  hace el código de ia está en la carpeta de Front-end en el apartado Home.

## Hotfix - Configuración de credenciales de la base de datos

- Se solicitó externalizar la configuración de acceso a la base de datos que estaba en `src/main/resources/application.properties`.
- Se modificó `application.properties` para importar opcionalmente el archivo local `.env` mediante `spring.config.import` y resolver `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` como variables de configuración. Se conservaron valores predeterminados equivalentes a la configuración anterior (H2 local, usuario `sa` y contraseña vacía).
- Se creó `.env` con los valores actuales de H2 para desarrollo local. El archivo está excluido por `.gitignore` y no debe subirse al repositorio.
- No se ejecutaron pruebas ni el build tras estos cambios.

## Hito 2 - Pruebas y verificación

### Uso de Mockito además de JUnit en las pruebas de PropertyService
- Para probar la publicación de un inmueble (FP-01, casos CP-01 a CP-03 de `TEST_PLAN.md`) sin base de datos, el agente propuso crear dobles de `PropertyRepository` y `UserRepository` con Mockito, además de JUnit. Mockito ya viene incluido en `spring-boot-starter-test`, por lo que no se modificó el `pom.xml`.
- **Prompt:** Se le pidió ayuda al agente para la realización de las pruebas ya que se hablaba sobre creación de dobles y no sabíamos lo que era, además de que
las pruebas debían de ser aisladas.
- **Respuesta del agente (resumen):** Propuso un test unitario de `PropertyService` con repositorios simulados con Mockito y una carpeta temporal (`@TempDir`) para las fotos

## Hito 3 - Mantenimiento de calidad con IA agéntica

### Documentación de paquetes Java a partir de incidencias de Sonar

- **Problema observado:** En SonarQube, sobre la rama `main` del proyecto `Software-Solutions`, se mostró una incidencia de mantenibilidad `java:S1228`: el paquete `es.uclm.rental_platform.repository` no tenía un archivo `package-info.java` con Javadoc. En la misma lista aparecían incidencias equivalentes para los paquetes raíz, `controller`, `service`, `config` y `domain`. La incidencia seleccionada se mostraba con severidad menor (*Minor*).
- **Solicitud al agente:** Se preguntó qué significaba la incidencia y después se pidió crear los archivos de documentación correspondientes a todos los paquetes con el mismo aviso.
- **Propuesta y decisión humana:** El agente explicó que `package-info.java` documenta un paquete Java y propuso crear seis archivos. El usuario revisó y aprobó ese alcance antes de la implementación.
- **Cambios realizados:** Se añadieron `package-info.java` para `es.uclm.rental_platform` y para sus paquetes `controller`, `service`, `repository`, `domain` y `config`. Solo se incorporó documentación Javadoc; no se modificó código funcional.
- **Verificación realizada:** `./mvnw -DskipTests compile` terminó con `BUILD SUCCESS`. No se ejecutaron tests porque el cambio solo añade documentación.
- **Pendiente:** No se ha vuelto a ejecutar Sonar para confirmar que las seis incidencias se hayan cerrado. Tampoco se registraron en esta intervención el Quality Profile ni el Quality Gate activos; esos datos quedan pendientes de revisión humana si se completa la ficha AI-03.

### Refactorización de literales duplicados en el issue #69

- **Problema:** SonarQube detectó seis incidencias `java:S1192` en `BookingController.java` y `DataInitializer.java`.
- **Uso del agente:** el equipo solicitó comprobar si las incidencias eran reales y recibir un plan de corrección antes de autorizar cambios. El equipo revisó y aprobó el plan, autorizó la implementación y revisó posteriormente los cambios.
- **Cambio:** centralización mediante constantes de los literales repetidos identificados en ambas clases.
- **Commit:** `ba06175bfeefd94133dca3fa726c9e9cd6dcfbf9`.
- **Verificación:** el equipo confirmó `./mvnw clean verify sonar:sonar` con `BUILD SUCCESS`; SonarQube registró las seis incidencias del alcance como `Fixed`. El commit no añadió ni modificó pruebas.
- **Límites de la evidencia:** no se conserva aquí el prompt ni la respuesta original del agente, no se ha identificado el agente/modelo y no se dispone del número de pruebas ejecutadas. El análisis global S10 se documenta por separado en el Plan de Calidad y no se atribuye exclusivamente a esta intervención.

### Apoyo de IA en las subissues de calidad de SonarQube

Se utilizó IA como apoyo para completar las subissues de calidad **#68, #69, #75, #80, #82, #83, #86, #93 y #102**, relacionadas con vulnerabilidades y las reglas `java:S1192`, `java:S1166`, `java:S1451`, `java:S6809`, `java:S4248`, `java:S5852`, `java:S1075` y `java:S1541`. Las nueve aparecen completadas en el tablero mostrado. El detalle disponible de #69 se registra arriba; no se conservan prompts ni registros individuales para todas las subissues.
