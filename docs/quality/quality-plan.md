# Plan de Calidad — Versión inicial

> **Objetivo:** definir de forma preliminar qué entendemos por calidad en el proyecto, qué problemas, limitaciones y deuda técnica conocemos y qué acciones se irán realizando durante su evolución.

Esta versión inicial se prepara antes de la entrega intermedia con carácter formativo. **El Plan de Calidad se evaluará íntegramente en la entrega final**, una vez incorporadas las evidencias de Sonar y la evolución del proyecto.

## 1. Identificación

- **Equipo / empresa:**  Software & Solutions
- **Fecha:** 19/12/2026
- **Versión del documento:** 0.3
- **Responsable de mantener el plan:** Mario Sierra Iniesta
- **Sprint actual del equipo:** 6

---

## 2. Alcance del Plan de Calidad

Este plan se aplica al estado actual del proyecto y se irá actualizando a medida que se incorporen nuevas técnicas y herramientas.

En este momento se centra en:

- fiabilidad básica de los flujos funcionales;
- mantenibilidad de la arquitectura;
- coherencia entre modelo, código y documentación;
- gestión correcta de configuración e integración;
- visibilidad y seguimiento de deuda técnica, limitaciones y problemas conocidos;
- protección de credenciales y datos sensibles;
- preparación para las sesiones posteriores de pruebas, verificación automatizada, cobertura, Sonar y mantenimiento de la calidad.

### Revisar cobertura en funcion de los Test-plan.md
> En esta versión inicial todavía no se establecen objetivos de cobertura ni resultados de Sonar, ya que estas técnicas se introducirán en sesiones posteriores.
> La cobertura se interpreta en relación con los requisitos verificados (ver TEST_PLAN.md), no como un porcentaje que perseguir por sí mismo.
> Esta versión se revisa en la entrega intermedia con finalidad formativa; la dimensión de **Calidad se evalúa al 100 % en la entrega final**.

---

## 3. Objetivos de calidad

### 3.1. Fiabilidad

Objetivo:

> Los flujos funcionales implementados deben poder ejecutarse de forma repetible y sin errores no controlados.

Criterios actuales:

- la aplicación arranca correctamente desde `main`;
- el build desde limpio finaliza correctamente;
- los datos persistentes se guardan y recuperan correctamente;
- las entradas inválidas reciben un tratamiento controlado;
- los errores conocidos no se ocultan.

---

### 3.2. Mantenibilidad

Objetivo:

> El código debe mantener una estructura comprensible y coherente con la arquitectura definida.

Criterios actuales:

- separación clara entre Controller, Service, Repository y entidades;
- la lógica de negocio no se concentra en los controladores;
- las clases y métodos tienen responsabilidades acotadas;
- las issues se mantienen con un alcance razonable;
- los cambios incluidos en una PR son comprensibles y están relacionados con su issue;
- las decisiones técnicas relevantes quedan documentadas.

---

### 3.3. Trazabilidad y configuración

Objetivo:

> Todo cambio relevante debe poder seguirse desde su requisito o issue hasta su integración.

Criterios actuales:

- cada funcionalidad relevante tiene issue;
- las ramas siguen la convención del proyecto;
- existe una Pull Request para integrar cambios;
- otra persona revisa la PR;
- `main` no recibe cambios directos injustificados;
- GitHub Project refleja el estado real del trabajo;
- la versión entregada puede identificarse y recuperarse.

---

### 3.4. Seguridad básica

Objetivo:

> El repositorio no debe contener información sensible ni configuraciones inseguras evidentes.

Criterios actuales:

- no se versionan contraseñas;
- no se versionan tokens;
- no se incluyen códigos temporales de autenticación;
- no se incluyen datos personales innecesarios;
- los archivos locales o sensibles se excluyen mediante `.gitignore` cuando corresponda.

---

### 3.5. Usabilidad mínima

Objetivo:

> La interfaz puede ser sencilla, pero debe permitir demostrar correctamente los casos de uso implementados.

Criterios actuales:

- los flujos principales son accesibles;
- los formularios muestran los campos necesarios;
- los mensajes de error son comprensibles;
- el resultado de una operación puede comprobarse;
- la demo puede repetirse desde una versión recuperada de `main`.

---

## 4. Problemas, limitaciones y aspectos pendientes

| Aspecto pendiente | Tipo | Acción prevista | Responsable | Estado |
|---|---|---|---|---|
| README desactualizado | Documentación | Revisar instrucciones antes de la entrega | Andrés Alejandro Rojas Cardona | Realizado |
| 2 vulnerabilidades criticas en seguridad descubiertas en sonar| Corrección | Corregir las vulnerabilidades | Mario Sierra Iniesta | Pendiente |
| Cierre AI-02.md | Documentacion | Revisar y cerrar el archivo | Mario Sierra Iniesta | Pendiente |
> El equipo debe adaptar esta tabla a los problemas, limitaciones o dependencias reales de su proyecto. No es necesario conservar ejemplos que no apliquen.

---

## 5. Deuda técnica conocida

Registrar únicamente deuda que el equipo conoce y ha decidido posponer de forma consciente.

| Deuda técnica | Motivo por el que se pospone | Prioridad | Acción futura |
|---|---|---|---|

| Importe incorrecto de tailwind | Frontend en ampliación y cuando se termine todo el frontend se descagarán las utilidades que se usen de tailwind | baja | Descargar utilidades del tailwind |

|java:S112 en SecurityConfig.java (línea 14): securityFilterChain(HttpSecurity http) throws Exception. Está en el mismo fichero que el fallo de login ya registrado|Candidata al Hito 3; se diagnostica en AI-03 antes de decidir|Media|Diagnóstico del equipo, decidir si se corrige o se acepta con justificación|

|481 Code Smells globales frente al máximo de 5 del Quality Gate|Son demasiados para corregirlos en bloque, hay que agruparlos por regla y fichero|Media|Triaje por reglas repetidas y zonas con más deuda|

|Cobertura de condiciones del 37,3 % frente al mínimo del 75 % del Quality Gate|Las pruebas actuales cubren solo la publicación de inmuebles|Media|Ampliar pruebas por funcionalidad según TEST_PLAN.md|

| Credenciales de prueba en `DataInitializer.java` | Se acepta para este proyecto porque el equipo ha decidido que esta clase de inicialización temporal no se integrará ni desplegará en producción. Si cambia esa decisión, las credenciales deberán retirarse o limitarse al perfil de desarrollo antes del despliegue | Alta | Mantener la clase fuera de la integración/despliegue de producción y revisar antes de cualquier cambio de alcance |
| Complejidad ciclomática de `HomeController.register` (12; umbral 10) | Se acepta porque el equipo considera que, para el tamaño y alcance actual del proyecto, el método sigue siendo comprensible y no concentra una complejidad que justifique dividirlo ahora | Baja | Revisar si se añaden más validaciones o ramas al flujo de registro |


### Deuda Resuelta

| Login de usuario que falla al intentar iniciar sesión | Nos hemos centrado en realizar la primera funcionalidad antes que en arreglar este fallo | media | Arreglar el SecurityConfig.java | **Corregido**

| Java:S1192 en `BookingController.java` y `DataInitializer.java` | Corregido y confirmado como Fixed en Sonar; commit `ba06175bfeefd94133dca3fa726c9e9cd6dcfbf9`| Rama: Development | Media | Cerrado |
| Java:S1192 en `HomeController.java`, `PropertyController.java` y `UserService.java` | Se centralizaron en constantes los nombres de vista y modelo, rutas y mensajes repetidos, conservando los valores observables. Verificación local completada; pendiente confirmar `Fixed` en Sonar | Rama/commit: por registrar | Media | Corregido en código; pendiente confirmar en Sonar |
| Java:S6809 en `UserService.java` y `BookingService.java` | Se eliminaron las llamadas internas a métodos `@Transactional`: las operaciones reutilizan helpers privados dentro de la transacción existente. Se mantienen los métodos públicos y los límites transaccionales necesarios. Tests afectados e integración de favoritos ejecutados; pendiente confirmar `Fixed` en Sonar | Rama/commit: por registrar | Media | Corregido en código; pendiente confirmar en Sonar |

| Java:S4248 en `BookingController.java` | Los patrones para quitar espacios y validar número de tarjeta, CVV y caducidad se compilan una vez y se reutilizan, conservando las validaciones | Rama/commit: por registrar | Media | Corregido en código; pendiente confirmar `Fixed` en Sonar |
| Java:S1075 en `HomeController.java` | Se justifica como falso positivo: `/listaDeseos` es una ruta interna estable de la aplicación, no una URL externa dependiente del entorno. Se conserva como constante para el mapeo y las redirecciones; las vistas usan la misma ruta fija sin configuración adicional | — | Baja | Justificación documentada; Sonar permanece en `Confirmed` porque la interfaz no ofrece otro estado |

Ejemplos posibles:

- validaciones todavía incompletas;
- manejo de errores mejorable;
- documentación pendiente;
- clases demasiado grandes;
- relaciones JPA provisionales;
- funcionalidades implementadas con una solución temporal.

> La deuda técnica no es un error oculto. Debe ser visible, justificada y planificada.

---

## 6. Criterios de revisión actuales

Antes de considerar una issue lista para integrarse, se comprobará:

- [X] tiene criterios de aceptación;
- [X] el cambio es trazable y está correctamente aislado cuando corresponde;
- [X] el código compila;
- [X] el proyecto ejecuta el build acordado;
- [X] existe una Pull Request cuando el cambio vaya a integrarse en `main`;
- [X] otra persona ha revisado el cambio;
- [X] el equipo comprende los cambios realizados;
- [X] la documentación afectada está actualizada;
- [X] el modelo está actualizado cuando corresponde;
- [X] el uso relevante de IA está declarado;
- [X] no se han incluido credenciales o datos sensibles.

---

## 7. Acciones iniciales antes de la entrega intermedia

| Acción | Responsable | Fecha límite | Estado |
|---|---|---|---|
| Comprobar `main` desde limpio |  |  | Realizado |
| Cerrar e integrar el Hito 1 |  |  | Realizado |
| Completar `AI-01-hito-funcional.md` |  |  | Realizado |
| Revisar README y documentación | Mario Sierra Iniesta | 23/12/2026 | Pendiente |
| Actualizar modelo/diagramas |  |  | Realizado |
| Revisar problemas pendientes y deuda técnica |  | 23/12/2026 | Pendiente |
| Identificar versión intermedia |  |  | Pendiente |
| Preparar demo |  |  | Realizado | (Aplicacion en funcionamiento)

---

## 8. Preparación para el siguiente bloque de trabajo

### Revisio

Antes de la Sesión 6, el equipo debería identificar:

- flujos funcionales más críticos;
- comportamientos más propensos a fallo;
- entradas válidas e inválidas relevantes;
- casos límite que deberían probarse;
- zonas del código que previsiblemente necesitarán mayor verificación.

Estos elementos servirán como punto de partida para:

- **S6:** diseño e implementación de pruebas con JUnit;
- **S7:** verificación automatizada con Maven, Surefire y JaCoCo;
- **S8:** análisis de calidad con Sonar;
- **Hito 2:** pruebas y verificación con IA agéntica.

El equipo deberá incorporar estas actividades a sus propios sprints o iteraciones, de acuerdo con su planificación y estado real del proyecto.

---

## 9. Revisión del plan

Este documento debe actualizarse cuando:

- cambie el alcance del proyecto;
- aparezcan nuevos problemas, limitaciones o dependencias relevantes;
- se detecte nueva deuda técnica;
- se incorporen pruebas;
- se obtenga la línea base de Sonar;
- se introduzcan métricas o criterios nuevos;
- se cierre una acción de calidad relevante.

### Próxima revisión prevista

- **Fecha / sesión:** 22/12/26
- **Responsable:** Mario Sierra Iniesta y Andrés Alejandro Rojas Cardona

---

## 10. Resumen

### Revision

> En 3–5 líneas, indicar cuáles son ahora mismo los principales objetivos de calidad del equipo, qué problema o limitación considera más importante y cuál es la acción prioritaria antes de la entrega intermedia.

El equipo prioriza la fiabilidad de los flujos principales, la mantenibilidad por capas y la trazabilidad de los cambios. 
La línea base de Sonar (14/12/2026) deja el Quality Gate en FAIL: 6 incidencias nuevas, 481 Code Smells globales y 37,8 % de cobertura de condiciones. 
La incidencia seleccionada para el Hito 3 es java:S112 en SecurityConfig.java, pendiente de diagnóstico humano y de decisión. 
La acción prioritaria es revisar y cerrar las reglas del quality-profile para poder centrarse en corregir los issue que vayan surgiendo
