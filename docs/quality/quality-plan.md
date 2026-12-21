# Plan de Calidad — Seguimiento S8

> **Objetivo:** definir de forma preliminar qué entendemos por calidad en el proyecto, qué problemas, limitaciones y deuda técnica conocemos y qué acciones se irán realizando durante su evolución.

Este plan se inició como versión preliminar y se actualiza con la línea base de Sonar y las decisiones de calidad de S8. **El Plan de Calidad se seguirá actualizando con la evolución del proyecto y las evidencias posteriores.**

## 1. Identificación

- **Equipo / empresa:**  Software & Solutions
- **Fecha:** 19/12/2026
- **Versión del documento:** 0.4 — cierre documental de S8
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

La cobertura se interpreta en relación con los requisitos verificados (ver `docs/testing/TEST_PLAN.md`), no como un porcentaje que perseguir por sí mismo. La línea base de Sonar registrada en S8 se detalla en la sección 5.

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
| Evidencia visual del dashboard de la línea base de S8 | Evidencia | Captura adjunta y asociada al commit `84408d5e42681ea9e534d0a80ae20d349fa7a863`; Sonar muestra la rama `main` | Mario Sierra Iniesta | Realizado |

![alt text](image.png)
Commit del código correspondiente a la captura: **`84408d5e42681ea9e534d0a80ae20d349fa7a863`**. El commit `3357619e3c27f8c5b754ac0b95bf60c664938822` corresponde al cambio donde se empezó a trabajar con Sonar.

> El equipo debe adaptar esta tabla a los problemas, limitaciones o dependencias reales de su proyecto. No es necesario conservar ejemplos que no apliquen.

---

## 5. Deuda técnica conocida

Registrar únicamente deuda que el equipo conoce y ha decidido posponer de forma consciente.

| Deuda técnica | Motivo por el que se pospone | Prioridad | Acción futura |
|---|---|---|---|

| Importe incorrecto de tailwind | Frontend en ampliación y cuando se termine todo el frontend se descagarán las utilidades que se usen de tailwind | baja | Descargar utilidades del tailwind |

|Hallazgo histórico `java:S112` en `SecurityConfig.java` (línea 14): `securityFilterChain(HttpSecurity http) throws Exception`|La regla se desactivó en el Quality Profile; por ello, el hallazgo de la línea base no es candidato vigente ni consta como corregido en código|Media|Mantener la decisión de perfil documentada y revisar si se reactiva la regla o cambia el alcance|

|481 Code Smells globales frente al máximo de 5 del Quality Gate|Son demasiados para corregirlos en bloque, hay que agruparlos por regla y fichero|Media|Triaje por reglas repetidas y zonas con más deuda|

|Cobertura de condiciones del 37,8 % frente al mínimo del 70,0 % del Quality Gate (dato registrado en AI-03; pendiente de cotejar con captura)|Las pruebas actuales cubren solo parte de las funcionalidades; priorizar conforme a `docs/testing/TEST_PLAN.md`|Media|Ampliar y verificar pruebas por funcionalidad; registrar nueva medición comparable|

| Credenciales de prueba en `DataInitializer.java` | Se acepta para este proyecto porque el equipo ha decidido que esta clase de inicialización temporal no se integrará ni desplegará en producción. Si cambia esa decisión, las credenciales deberán retirarse o limitarse al perfil de desarrollo antes del despliegue | Alta | Mantener la clase fuera de la integración/despliegue de producción y revisar antes de cualquier cambio de alcance |
| Complejidad ciclomática de `HomeController.register` (12; umbral 10) | Se acepta porque el equipo considera que, para el tamaño y alcance actual del proyecto, el método sigue siendo comprensible y no concentra una complejidad que justifique dividirlo ahora | Baja | Revisar si se añaden más validaciones o ramas al flujo de registro |


### Deuda Resuelta

| Login de usuario que falla al intentar iniciar sesión | Nos hemos centrado en realizar la primera funcionalidad antes que en arreglar este fallo | media | Arreglar el SecurityConfig.java | **Corregido**

| Java:S1192 en `BookingController.java` y `DataInitializer.java` | Corregido y confirmado como Fixed en Sonar; commit `ba06175bfeefd94133dca3fa726c9e9cd6dcfbf9`| Rama: Development | Media | Cerrado |
| Java:S1192 en `HomeController.java`, `PropertyController.java` y `UserService.java` | Se centralizaron en constantes los nombres de vista y modelo, rutas y mensajes repetidos, conservando los valores observables. Verificación local completada; pendiente confirmar `Fixed` en Sonar | Rama/commit: por registrar | Media | Corregido en código; pendiente confirmar en Sonar |
| Java:S6809 en `UserService.java` y `BookingService.java` | Se eliminaron las llamadas internas a métodos `@Transactional`: las operaciones reutilizan helpers privados dentro de la transacción existente. Se mantienen los métodos públicos y los límites transaccionales necesarios. Tests afectados e integración de favoritos ejecutados; pendiente confirmar `Fixed` en Sonar | Rama/commit: por registrar | Media | Corregido en código; pendiente confirmar en Sonar |

| Java:S4248 en `BookingController.java` | Los patrones para quitar espacios y validar número de tarjeta, CVV y caducidad se compilan una vez y se reutilizan, conservando las validaciones | Rama/commit: por registrar | Media | Corregido en código; pendiente confirmar `Fixed` en Sonar |
| Java:S1075 en `HomeController.java` | Se justifica como falso positivo: `/listaDeseos` es una ruta interna estable de la aplicación, no una URL externa dependiente del entorno. Se conserva como constante para el mapeo y las redirecciones; las vistas usan la misma ruta fija sin configuración adicional | — | Baja | Justificación documentada; Sonar permanece en `Confirmed` porque la interfaz no ofrece otro estado |

### Línea base de Sonar registrada en S8

- **Fecha/hora registrada:** 14/12/2026, 11:58 (pendiente de validar con la captura).
- **Rama desde la que se lanzó localmente:** `Development`.
- **Rama que muestra la interfaz web de Sonar:** `main`. Se conserva esta diferencia explícitamente; el dashboard no confirma por sí solo qué rama local originó el análisis.
- **Commit del código correspondiente a la captura:** `84408d5e42681ea9e534d0a80ae20d349fa7a863` (confirmado por el equipo). Sonar muestra la rama `main`, aunque el escaneo se lanzó desde `Development`.
- **Commit donde se empezó a trabajar con Sonar:** `3357619e3c27f8c5b754ac0b95bf60c664938822` (`Añadido analisis con Sonar`); no es el commit del código de la captura.
- **Quality Gate registrado:** `Software&Solutions`, FAIL.
- **Configuración del Quality Gate mostrada en la captura de configuración:** aparece como `DEFAULT` y compatible con *Clean as You Code*. Las condiciones visibles son de código nuevo: Issues > 0; Security Hotspots Reviewed < 100 %; Coverage < 75,0 %; Duplicated Lines > 3,0 %; Maintainability Rating peor que A; Blocker Issues > 0; y Critical Issues > 0. La captura no muestra fecha, por lo que no se confirma si esta era la configuración aplicada al análisis anterior.
- **Evidencia de la configuración:** valores transcritos de la captura compartida; falta guardar esa captura junto al proyecto para conservarla como evidencia visual.
- **Captura recibida — medidas de código nuevo:** el Quality Gate aparece como `Failed`, con 1 condición fallida. `2 New Blocker Issues > 0` incumple el gate. La tarjeta de incidencias muestra `7 New issues`, con requisito `≤ 50`; la cobertura es `87,8 %` (requisito `≥ 75,0 %`, sobre 352 líneas nuevas); la duplicación es `0,0 %` (requisito `≤ 3,0 %`, sobre 3k líneas nuevas) y hay `0` Security Hotspots. La captura indica que el último análisis fue hace 4 minutos, pero no muestra fecha/hora absoluta, rama ni commit.
- **Diferencia entre capturas:** la captura de medidas muestra `7 New issues` con requisito `≤ 50` y una sola condición fallida; la captura de configuración actual muestra `Issues > 0` y `Blocker Issues > 0` entre las condiciones del gate. No se puede asegurar que ambas capturas correspondan a la misma versión/configuración del Quality Gate.
- **Datos globales registrados anteriormente en AI-03:** 481 Code Smells y 37,8 % de cobertura de condiciones frente a un mínimo de 70,0 %. Son valores anotados en otra medición/configuración y no se deben presentar como condiciones actuales confirmadas del gate.
- **Intervención de calidad documentada para Hito 3:** issue #69, `Java:S1192` en `BookingController.java` y `DataInitializer.java`, corregida y cerrada. La antigua referencia a `Java:S112` queda como hallazgo histórico de una regla desactivada, no como candidata vigente.
- **Evidencia:** captura conservada en `docs/quality/image.png`, asociada al commit `84408d5e42681ea9e534d0a80ae20d349fa7a863`. La captura no muestra fecha/hora absoluta. No contiene tokens ni credenciales.

La ficha de AI-03 se empezó en `test/62-Analisis-calidad-sonar` y se desarrolló principalmente en `Development`. Ese historial de edición se documenta por separado del análisis: el escaneo se lanzó desde `Development`, mientras Sonar muestra `main`.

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

> En 3–5 líneas, resumir los objetivos, la evidencia y la siguiente acción de calidad.

El equipo prioriza la fiabilidad de los flujos principales, la mantenibilidad por capas y la trazabilidad de los cambios. 
La línea base global registrada en AI-03 anota 481 Code Smells y 37,8 % de cobertura de condiciones; son datos de una medición anterior y no se presentan como condiciones actuales confirmadas del gate. Una captura posterior de código nuevo muestra 1 condición fallida: 2 New Blocker Issues frente al máximo 0; cobertura (87,8 %) y duplicación (0,0 %) cumplen sus umbrales. El equipo asocia esa captura al commit `84408d5e42681ea9e534d0a80ae20d349fa7a863`; Sonar muestra `main` y la captura no muestra una fecha absoluta. La configuración de gate compartida después tiene condiciones distintas de las que aparecen en la captura de medidas, por lo que falta confirmar cuál estaba vigente para ese análisis y guardar la captura de configuración. La intervención ya cerrada que se documenta es el issue #69, `Java:S1192`, en `BookingController.java` y `DataInitializer.java`. `Java:S112` queda como hallazgo histórico de una regla desactivada, no como candidata vigente.
