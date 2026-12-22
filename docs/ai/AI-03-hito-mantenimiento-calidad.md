# AI-03 — Hito 3 · Mantenimiento de la calidad con IA agéntica

> **Ingeniería del Software II · Laboratorio 2026-2027**
>
> Esta ficha documenta una intervención de mantenimiento sobre código existente. Se evalúa la identificación humana del problema, el contraste con un agente, la aprobación del plan, la implementación supervisada y la verificación posterior.

**Intervención:** corrección de seis incidencias `java:S1192` en `BookingController.java` y `DataInitializer.java`, issue #69.

---

## 1. Identificación

- **Equipo:** Software & Solutions.
- **Integrantes:** Andrés Alejandro Rojas Cardona; Mario Sierra Iniesta; Aitor Vadillo Sanchez; Miguel Romo Serrano; Pablo Calderon Bermejo.
- **Repositorio:** https://github.com/Aarc0/Software-Solutions
- **Rama de trabajo:** `Development`; la ficha comenzó a editarse en `test/62-Analisis-calidad-sonar`.
- **Issue:** [#69](https://github.com/Aarc0/Software-Solutions/issues/69).
- **Regla:** `java:S1192` — duplicación de literales String.
- **Archivos:** `BookingController.java` y `DataInitializer.java`.
- **Commit de corrección registrado:** `ba06175bfeefd94133dca3fa726c9e9cd6dcfbf9`.
- **Quality Profile:** Java `Software&Solutions`; XML `Sonar way`.
- **Quality Gate:** `Software&Solutions`.
- **Responsable principal:** Mario Sierra Iniesta.
- **Contribución individual restante:** pendiente de enlazar a registros del equipo.

## 2. Punto de partida y selección del objetivo

### Evidencia de partida

La línea base de S8 se registró el **14/12/2026 a las 11:58**. El historial Git sitúa el inicio del trabajo con Sonar (`3357619e`) ese mismo día a las 11:39, por lo que es compatible con ese registro, aunque no está confirmado que fuera la versión analizada. El análisis se lanzó desde `Development` y SonarQube lo muestra como `main`.

La captura `docs/quality/image.png` **no es la línea base**: se añadió al repositorio el 21/12/2026 y muestra la medición posterior. El equipo la asocia al commit `84408d5e42681ea9e534d0a80ae20d349fa7a863`, del 21/12/2026, que ya incluye la corrección `ba06175`.

### Análisis final posterior

El análisis final S10, del **22/12/2026 a las 10:46:52 (hora española)**, presenta **Quality Gate `PASSED`**. El perfil Java `Software&Solutions` queda con **604 reglas activas, 42 inactivas y 0 sobrescritas**; las cifras 606/40 y el fallo del gate citados en esta sección son históricos. Las métricas y la configuración final se detallan en el [Plan de Calidad](../quality/quality-plan.md) (secciones 5.2 a 5.4).

### Problema seleccionado

| Archivo | Literal | Repeticiones | Estado posterior |
|---|---|---:|---|
| `BookingController.java` | `cancelPolicies` | 4 | Fixed |
| `BookingController.java` | `reservation` | 4 | Fixed |
| `BookingController.java` | `property` | 4 | Fixed |
| `BookingController.java` | `errorMessage` | 3 | Fixed |
| `DataInitializer.java` | `renter` | 3 | Fixed |
| `DataInitializer.java` | `owner` | 3 | Fixed |

Las seis incidencias figuran como Code Smell, Maintainability, Critical y Adaptability.

### Motivo de selección

Problema real y localizado, riesgo de inconsistencias futuras, solución acotada y verificable sin añadir funcionalidad. El issue #69 identifica las dos clases y el objetivo de sustituir literales repetidos por constantes.

### Comprensión de Quality Profile y Quality Gate

Java utiliza `Software&Solutions` (**606 reglas activas, 40 inactivas, 0 sobrescritas**), perfil predeterminado que no hereda de `Sonar way`. XML utiliza `Sonar way`. El equipo registró la desactivación de `java:S1120`, `java:S1106`, `java:S1451` y `java:S112`, y activaciones de mantenibilidad el 15/12/2026; falta cotejar cada regla individualmente.

El gate `Software&Solutions` tiene condiciones para código nuevo: **0 issues, 100 % hotspots revisados, ≥75 % cobertura, ≤3 % duplicación, rating A, 0 Blocker y 0 Critical**. En la medición del 21/12 fallaba por **2 Blocker** en contraseñas de prueba de `DataInitializer.java`, ajenos a `java:S1192`. La captura de medidas muestra ≤50 New Issues mientras la de configuración muestra 0: no se conoce la fecha efectiva de ese cambio. El detalle y las métricas generales se conservan en el [Plan de Calidad](../quality/quality-plan.md).

| Regla desactivada | Qué comprueba | Motivo documentado |
|---|---|---|
| `java:S1120` | Indentación | No priorizada en el triaje actual |
| `java:S1106` | Posición de llaves | No priorizada en el triaje actual |
| `java:S1451` | Cabecera de licencia | No necesaria para el alcance del proyecto |
| `java:S112` | Excepciones genéricas | Hallazgo histórico en `SecurityConfig.java`; no se considera corregido |

El 15/12/2026 se activaron reglas de mantenibilidad (complejidad de métodos, tamaño de lambdas y `switch`, `else` final, excepciones comprobadas, entre otras) para reforzar el objetivo de mantenibilidad del Plan de Calidad. Una versión anterior de esta ficha anotaba como perfil `Perfil_AlquilaYa`; se toma `Software&Solutions` como nombre vigente, pendiente de confirmarlo en SonarQube.

En los registros iniciales constan tres condiciones fallidas: 6 nuevas incidencias (máximo 0), 481 Code Smells globales (máximo 5) y 37,8 % de cobertura de condiciones (mínimo 70 %).

### Adecuación de la intervención

- [x] Incidencia real, localizada y priorizada.
- [x] Alcance acotado y sin nueva funcionalidad.
- [x] Solución verificable mediante Maven y SonarQube.
- [x] Issue #69 cerrado y seis incidencias Fixed.

## 3. Diagnóstico humano previo

### Comprensión del problema

El equipo detectó en SonarQube que un mismo literal String se repetía en distintos puntos de las clases afectadas. La causa probable era escribir los valores directamente en varias instrucciones en lugar de reutilizar constantes. El riesgo era cambiar unas apariciones y olvidar otras. El objetivo era **conservar exactamente los valores y el comportamiento funcional**, mejorando la mantenibilidad.

### Alternativas técnicas aplicables

| Alternativa | Ventaja | Riesgo | Verificación |
|---|---|---|---|
| No intervenir | Sin cambios inmediatos | Mantiene la deuda | Incidencias persisten |
| Constantes locales por clase | Cambio pequeño y claro | Sustitución incorrecta | Tests y Sonar |
| Abstracción compartida mayor | Reutilización transversal | Amplía el alcance | Regresión más amplia |

**Nota:** estas son alternativas técnicas razonables, no se dispone de prueba de que todas fueran debatidas formalmente antes del prompt.

### Propuesta humana inicial

El equipo decidió pedir primero al agente que comprobara la veracidad de las incidencias y presentara un plan; no autorizó la modificación inmediata. El alcance se limitó al problema señalado en las clases del issue #69.

## 4. Contexto proporcionado al agente

- **Información confirmada:** regla `java:S1192`, clases afectadas, hallazgo de SonarQube y petición de comprobación y plan.
- **Herramienta/agente y modelo:** pendiente de identificar.
- **AGENTS.md, skills, TEST_PLAN y QUALITY_PLAN proporcionados explícitamente:** no confirmado.

### Prompt principal

**Reconstrucción fiel de la solicitud relatada por el equipo, no transcripción literal:**

> SonarQube ha detectado incumplimientos de `java:S1192` en `BookingController.java` y `DataInitializer.java`. Comprueba en el código si son reales y, si lo son, propón un plan para corregirlas. No implementes todavía: primero revisaré la propuesta.

El equipo confirmó que revisó el plan antes de autorizar la implementación.

## 5. Análisis y propuesta del agente

### Interpretación del problema

El agente recibió la petición de contrastar el hallazgo con el código y presentar un plan. La solución que finalmente se aplicó consistió en centralizar literales repetidos mediante constantes. No se conserva aquí la respuesta original, por lo que **no se atribuyen al agente alternativas, riesgos o pruebas específicas no confirmadas**.

### Recomendación aplicada

| Archivo | Cambio finalmente aplicado |
|---|---|
| `BookingController.java` | Constantes para `cancelPolicies`, `reservation`, `property` y `errorMessage` |
| `DataInitializer.java` | Constantes para `renter` y `owner` |

Riesgos técnicos a controlar: alterar valores, nombres de vistas/modelo o datos iniciales, o introducir cambios fuera de alcance.

## 6. Comparación humano–agente y decisión aprobada

### Comparación de los análisis

| Aspecto | Diagnóstico humano | Intervención agéntica documentada | Conclusión |
|---|---|---|---|
| Causa | Literales repetidos | Se solicitó confirmar el hallazgo | Se abordó el problema detectado |
| Impacto | Mantenibilidad | Plan de corrección revisado | Objetivo compatible |
| Alternativas | Centralizar valores era opción técnica | Detalle original pendiente | No se inventan propuestas |
| Riesgos | Preservar valores y comportamiento | Cambios acotados a las clases | Revisión y regresión necesarias |
| Verificación | Maven y Sonar | Reanálisis ejecutado | Seis Fixed |

### Revisión humana

El equipo revisó el plan recibido y **aprobó su ejecución antes de que el agente modificara el código**. Tras la integración, revisó también los cambios implementados. No se han comunicado propuestas rechazadas ni ajustes concretos; queda pendiente contrastar el historial original.

### Plan final aprobado

1. Comprobar las incidencias de `java:S1192`.
2. Centralizar los literales duplicados mediante constantes.
3. Preservar valores y comportamiento de los métodos.
4. Ejecutar `./mvnw clean verify sonar:sonar`.
5. Revisar que las seis incidencias aparezcan como Fixed.

Este es un **resumen del procedimiento confirmado**, no copia literal del plan del agente.

### Límites

Archivos: `BookingController.java` y `DataInitializer.java`. Fuera de alcance: nuevas funcionalidades y cambios de reglas de negocio. Deben conservarse los valores de los literales.

## 7. Implementación o refactorización supervisada

### Tipo de mantenimiento

Mantenimiento **preventivo/perfectivo**, refactorización orientada a mantenibilidad y resolución de deuda técnica.

### Cambios realizados

| Archivo | Cambio | Motivo |
|---|---|---|
| `BookingController.java` | Constantes para cuatro literales repetidos | Resolver cuatro incidencias |
| `DataInitializer.java` | Constantes para dos literales repetidos | Resolver dos incidencias |

- **Commit registrado:** `ba06175bfeefd94133dca3fa726c9e9cd6dcfbf9`.
- **Revisión humana:** plan aprobado antes de implementar; cambios revisados después de integrar.
- **Diff:** el commit `ba06175` (19/12/2026) modifica `BookingController.java`, `DataInitializer.java` y documentación; no modifica tests.
- **Ajustes concretos durante la implementación:** pendientes de documentar.
- **Situación posterior:** `DataInitializer.java` se eliminó de `Development` en el commit `5a70b70` (21/12/2026). Las constantes de `BookingController.java` siguen presentes.
- **Problemas durante implementación:** no comunicados; no se afirma que no existieran.

### Revisión del diff

- [x] El equipo confirmó una revisión humana posterior.
- [x] Las incidencias seleccionadas aparecen Fixed.
- [x] Archivos de código modificados comprobados en el diff de `ba06175`.

## 8. Pruebas de regresión y verificación

### Riesgo de regresión

Sustituir incorrectamente nombres de modelo/vistas, mensajes o valores usados por la inicialización de datos. Deben conservarse los valores y flujos originales.

### Pruebas existentes reutilizadas

Se ejecutaron las verificaciones configuradas en Maven hasta la fase `verify`. No se dispone del listado exacto ni del número de pruebas; se debe recuperar de Surefire/JaCoCo si se requiere evidencia detallada.

### Pruebas añadidas o modificadas

El commit `ba06175` no añade ni modifica pruebas.

### Ejecución reproducible

`./mvnw clean verify sonar:sonar`

| Comprobación | Resultado |
|---|---|
| Maven `clean verify` | `BUILD SUCCESS`, confirmado por el equipo |
| Análisis SonarQube | Ejecutado posteriormente |
| Incidencias del issue #69 | 6 Fixed |
| Revisión humana del código | Realizada después de integrar |
| Número de pruebas | Pendiente de recuperar |

**Alcance de la evidencia:** el build supera las verificaciones configuradas; esto no demuestra cobertura exhaustiva de todos los flujos.

## 9. Nuevo análisis de calidad y comparación antes/después

### Ejecución de Sonar

Para el Hito 3, el equipo ejecutó `./mvnw clean verify sonar:sonar` después de implementar el cambio y confirmó `BUILD SUCCESS` y seis incidencias `Fixed`. El análisis final identificado a continuación es posterior en la evolución global del proyecto y no se atribuye exclusivamente al Hito 3.

**Identificación del análisis global final:** ID `5e3ffa2b-f28d-4d1e-b417-1e6d83ad9464`; fecha `2026-12-22T09:46:52+0000` (22/12/2026, 10:46:52 hora española); revisión Git registrada por SonarQube `44c6b3b7d177be2b238177bfc8eb1d04a7d167f0`; versión `0.0.1-SNAPSHOT`; Quality Gate `PASSED`. SonarQube registró esa misma revisión en el análisis anterior de las 10:20:56.

El análisis se ejecutó después de modificar el código de #102 y antes de crear el commit posterior `8fef487f5083bef77d6f0d468a14ad182b7faf1c`. El equipo confirma que había cambios locales sin confirmar al ejecutar SonarQube. La revisión `44c6b3b7d177be2b238177bfc8eb1d04a7d167f0` es el SHA registrado por el análisis, no el commit `8fef487`; ese SHA por sí solo no demuestra que el árbol analizado equivalga exactamente al commit ni que excluyera la corrección. La correspondencia exacta queda sin demostrar. El análisis refleja la evolución global, no solo el Hito 3.

Entre los análisis de las 10:20:56 y 10:46:52, el Quality Profile registró la desactivación de dos reglas de mantenibilidad a las 10:32. Por ello, no se atribuye toda la variación de mantenibilidad a cambios del código ni a la intervención del agente.

### Comparación

| Indicador | Antes | Después | Interpretación |
|---|---|---|---|
| `java:S1192`, issue #69 | 6 incidencias | 6 Fixed | Objetivo cumplido |
| Estructura del código | Literales repetidos | Constantes reutilizadas | Mejora de mantenibilidad |
| Maven | Sin resultado previo individualizado | BUILD SUCCESS | Verificación posterior correcta |
| Quality Gate | FAILED histórico y en la medición del 21/12 | **PASSED**, análisis `5e3ffa2b-f28d-4d1e-b417-1e6d83ad9464` del 22/12/2026, 10:46:52 | Evolución global del proyecto, no solo del Hito 3; revisión registrada `44c6b3b7d177be2b238177bfc8eb1d04a7d167f0` |
| Cobertura | 80,9 % global; 87,8 % nuevo (21/12) | 79,9 % global; 87,1 % nuevo (final) | Ligero descenso; no atribuible al Hito 3 |
| Duplicación | 0,0 % global y nuevo (21/12) | 0,0 % global y nuevo (final) | No mide específicamente literales |
| Quality Profile | Historial con cambios | `Software&Solutions` | Contexto no idéntico confirmado |

### Quality Gate final

**Quality Gate `Software&Solutions`: `PASSED`.**

Este resultado corresponde al análisis global de arriba, ejecutado antes del commit posterior `8fef487` de #102. No demuestra por sí solo el resultado de analizar directamente ese commit; tampoco permite establecer la equivalencia exacta entre el árbol de trabajo analizado y el contenido del commit.

| Código nuevo | Valor final |
|---|---:|
| New Issues | 0 |
| Coverage | 87,1 % |
| Duplications | 0,0 % |
| Security Hotspots | 0 |

| Código global | Medición del 21/12 | Análisis final |
|---|---:|---:|
| Security Issues | 2 | 0 |
| Reliability Issues | 0 | 0 |
| Maintainability Issues | 37 | 31 (rating A) |
| Coverage | 80,9 % | 79,9 % |
| Duplications | 0,0 % | 0,0 % |
| Security Hotspots | 0 | 0 |

La mejora general corresponde a varias intervenciones y parte de la variación en mantenibilidad podría deberse a cambios del Quality Profile. **No debe atribuirse exclusivamente al Hito 3.** La evolución completa está en el [Plan de Calidad](../quality/quality-plan.md) (secciones 5.7 y 5.8).

### Consistencia de la comparación

No se ha demostrado que todas las capturas usen idénticos umbrales, perfil, rama y commit. Por ello, **la conclusión se limita a las seis incidencias concretas en estado Fixed** y al build satisfactorio, no a una mejora porcentual global atribuible al agente.

- **¿Mismo Quality Profile antes y después?** No confirmado; consta una activación de reglas el 15/12/2026.
- **¿Mismo Quality Gate antes y después?** No confirmado; las capturas muestran umbrales distintos (≤50 y 0 nuevas incidencias).

### Resultado sobre el problema seleccionado

- [x] Resuelto según SonarQube: seis incidencias Fixed.
- [x] Se ha realizado verificación Maven.
- [ ] Recuperar/archivar la evidencia individual y la fecha/SHA del análisis que marcó las seis incidencias del #69 como `Fixed`; el análisis final global indicado arriba no sustituye esa trazabilidad. La captura del 21/12 se asocia a `84408d5`.

En el proyecto hay **13 incidencias `java:S1192` Fixed** en cinco clases, pero **solo seis** corresponden al alcance documentado del issue #69. Las siete restantes se registran en el Plan de Calidad.

## 10. Actualización de documentación y deuda técnica

### `docs/quality/quality-plan.md`

- [x] Regla, problema, decisión y resultado del issue #69 registrados.
- [x] Perfiles, gate y métricas observadas documentados.
- [x] Deuda abierta y justificaciones registradas.
- [ ] Incorporar enlaces a las evidencias originales.

### Deuda pendiente

El análisis final muestra **0 Security Issues** y **0 New Issues**, pero quedan **31 incidencias globales de mantenibilidad** (1 de impacto alto, 19 medio y 11 bajo). La deuda técnica no está cerrada.

| Deuda pendiente | Acción |
|---|---|
| 31 incidencias de mantenibilidad | Clasificadas por impacto, regla y riesgo |
| Contraseñas de prueba en el historial de Git | No reutilizarlas en ningún sistema real |
| `8fef487` (#102) en `Release`, no en `Development` | Llevar el cambio a `Development` |
| Otras correcciones sin estado `Fixed` confirmado | Comprobar en SonarQube |

Las dos incidencias Blocker de `DataInitializer.java` (líneas 32 y 38) figuraban como `Confirmed` el 21/12. La clase se eliminó después (`5a70b70`), lo que es coherente con el resultado final de 0 Security Issues; no consta el estado individual de cada incidencia.

**Última corrección del proyecto registrada:** `8fef487f5083bef77d6f0d468a14ad182b7faf1c`, issue #102, regla `java:S1541`, complejidad ciclomática de `HomeController.register`. Pertenece al mantenimiento general, **no al Hito 3 (issue #69)**. SonarQube ejecutó el análisis final antes de ese commit. El detalle está en el [Plan de Calidad](../quality/quality-plan.md).

## 11. Evidencias

| Evidencia | Referencia | Estado |
|---|---|---|
| Línea base Sonar (14/12) | Valores anotados en la sección 2 | Falta captura |
| Medición posterior | [`docs/quality/image.png`](../quality/image.png) | Captura añadida el 21/12 |
| Perfil Java / XML | `Software&Solutions` / `Sonar way` | Identificados |
| Quality Gate | `Software&Solutions` | Condiciones registradas |
| Análisis final S10 | [Plan de Calidad, sección 5.4](../quality/quality-plan.md) | ID `5e3ffa2b-f28d-4d1e-b417-1e6d83ad9464`; 22/12/2026, 10:46:52; revisión registrada `44c6b3b7d177be2b238177bfc8eb1d04a7d167f0`; `PASSED`; capturas incluidas en el Plan |
| Configuración final del perfil Java | [Plan de Calidad, sección 5.2](../quality/quality-plan.md) | 604 activas, 42 inactivas, 0 sobrescritas; capturas del perfil y de las reglas incluidas en el Plan |
| Issue | [#69](https://github.com/Aarc0/Software-Solutions/issues/69) | Cerrado según equipo |
| Diagnóstico humano | Identificación de `java:S1192` | Relato documentado |
| Prompt | Reconstrucción en sección 4 | Falta original |
| Propuesta del agente | Plan revisado y aprobado | Falta respuesta original |
| Decisión humana | Aprobación antes de implementar | Confirmada por equipo |
| Implementación | `ba06175bfeefd94133dca3fa726c9e9cd6dcfbf9` | Commit registrado |
| Diff y revisión | Commit `ba06175`; revisión humana posterior | Falta registro de revisión |
| Maven | `BUILD SUCCESS` | Confirmado por equipo; falta log |
| Sonar posterior del Hito 3 | 6 incidencias Fixed | Confirmado por consulta; fecha/SHA y evidencia individual por archivar |
| Plan de Calidad | [docs/quality/quality-plan.md](../quality/quality-plan.md) | Actualizado |
| PR | Sin PR específica; incluido después en la PR #97 (`Development` → `Release`) | Falta revisión documentada |

## 12. Pull Request, integración y revisión

- **Issue:** [#69](https://github.com/Aarc0/Software-Solutions/issues/69).
- **Rama de trabajo:** `Development`.
- **Commit registrado:** `ba06175bfeefd94133dca3fa726c9e9cd6dcfbf9`.
- **PR:** `ba06175` es un commit directo en `Development`; se incorporó a `Release` con la PR #97.
- **Revisor:** pendiente de identificar.
- **Integración:** el equipo confirma que los cambios se revisaron después de integrarse.

### Revisión de la PR

- [x] Problema identificado y corrección justificada.
- [x] Plan aprobado antes de implementar.
- [x] Revisión humana posterior comunicada.
- [x] Build y Sonar ejecutados; seis incidencias Fixed.
- [x] Registro del revisor.
- [ ] Log de pruebas archivado. (no ha log explicito)
- [ ] Historial original del agente adjunto. (no hay historial explicito del agente)

### Observaciones del revisor

Pendiente de recuperar del registro de revisión.

## 13. Conclusión y defensa

### Conclusión

El equipo seleccionó seis incidencias `java:S1192` detectadas por SonarQube en `BookingController.java` y `DataInitializer.java` (issue #69). Antes de modificar el código, pidió al agente comprobar el hallazgo y proponer un plan. El equipo revisó y aprobó dicho plan; posteriormente el agente implementó la centralización de literales mediante constantes. Tras integrar los cambios, el equipo los revisó y ejecutó `./mvnw clean verify sonar:sonar`, con `BUILD SUCCESS`. SonarQube registró las seis incidencias como `Fixed`.

1. **Éxito del Hito 3:** seis incidencias `java:S1192` corregidas y `Fixed`, una mejora concreta de mantenibilidad.
2. **Evolución global de SonarQube:** entre el 21/12 y el análisis final, las Security Issues pasaron de 2 a 0 y las de mantenibilidad de 37 a 31, mientras la cobertura global bajó de 80,9 % a 79,9 %. No se atribuye exclusivamente a este hito.
3. **Quality Gate final:** `PASSED`. El fallo del 21/12 se debía a dos Blocker de contraseñas de prueba, ajenos a `java:S1192`.
   El análisis global final se registró con la revisión `44c6b3b7d177be2b238177bfc8eb1d04a7d167f0` antes del commit posterior `8fef487` de #102; la equivalencia exacta del árbol analizado con ese commit no está demostrada.
4. **Deuda pendiente:** quedan 31 incidencias de mantenibilidad, las contraseñas antiguas en el historial de Git y evidencias de trazabilidad por archivar.

### Estado final

- [x] Problema real seleccionado y justificado.
- [x] Diagnóstico humano inicial descrito.
- [x] Solicitud de análisis al agente documentada.
- [x] Plan revisado y aprobado antes de implementar.
- [x] Implementación agéntica y revisión humana posterior.
- [x] Maven `BUILD SUCCESS` y Sonar posterior.
- [x] Seis incidencias Fixed.
- [x] Perfil, gate y deuda interpretados.
- [x] Plan de Calidad actualizado.
- [ ] Historial original del agente, revisor y log de pruebas vinculados.
- [ ] Uso de IA en `java:S1192` registrado en `docs/ai/AI_USAGE.md`.
- [ ] Auditoría final desde entorno limpio documentada.

---

