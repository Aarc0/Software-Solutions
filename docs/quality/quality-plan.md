# Plan de Calidad — Seguimiento S8, S9 y S10

> **Ingeniería del Software II · Laboratorio 2026-2027**
>
> **Objetivo:** definir los criterios de calidad del proyecto, identificar y priorizar problemas y deuda técnica, registrar las decisiones adoptadas y evaluar la evolución de la calidad mediante pruebas automatizadas y SonarQube.

Este plan se inició en S8 y se actualiza con las intervenciones de S9 y las evidencias disponibles para la auditoría S10. No se persigue únicamente obtener métricas favorables, sino justificar decisiones y comprobar mejoras reales.

---

## 1. Identificación

- **Equipo / empresa:** Software & Solutions.
- **Fecha de actualización:** 22/12/2026.
- **Versión:** 1.0 — cierre de calidad S8-S10.
- **Responsable:** Mario Sierra Iniesta.
- **Sprint:** 6 (último registrado).
- **Repositorio:** https://github.com/Aarc0/Software-Solutions
- **Rama de desarrollo:** `Development`.
- **Rama prevista de producción:** `main`.
- **SonarQube:** Community Edition 10.4.1; project key `Software-Solutions`.
- **Último análisis:** 22/12/2026 a las 10:46:52 (hora española; `2026-12-22T09:46:52+0000` UTC), ID `5e3ffa2b-f28d-4d1e-b417-1e6d83ad9464`, versión `0.0.1-SNAPSHOT`, Quality Gate `PASSED`. SonarQube registró la revisión Git `44c6b3b7d177be2b238177bfc8eb1d04a7d167f0`; el análisis se ejecutó antes del commit posterior `8fef487` de #102.

## 2. Alcance del Plan de Calidad

El plan abarca fiabilidad de los flujos, mantenibilidad de la arquitectura, coherencia entre modelo y código, integración y trazabilidad en GitHub, seguridad básica, gestión de deuda, pruebas con Maven y análisis SonarQube. El detalle de pruebas se conserva en `docs/testing/TEST_PLAN.md`. La cobertura se interpreta según los requisitos comprobados, no como un porcentaje aislado.

## 3. Objetivos de calidad

### 3.1. Fiabilidad

**Objetivo:** los flujos implementados deben poder ejecutarse repetidamente sin errores no controlados.

- Arranque y compilación reproducibles.
- Persistencia y tratamiento controlado de entradas inválidas.
- Errores conocidos visibles.
- Mantenimiento sin regresiones.

**Verificación del Hito 3:** el equipo ejecutó `./mvnw clean verify sonar:sonar` y confirmó `BUILD SUCCESS`.

### 3.2. Mantenibilidad

**Objetivo:** arquitectura comprensible y cambios localizados.

- Separación Controller, Service, Repository y entidades.
- Responsabilidades acotadas y complejidad controlada.
- Reducción de literales duplicados y patrones repetidos.
- PR comprensibles, decisiones técnicas documentadas.

Se han tratado `java:S1192`, `java:S6809` y `java:S4248`. La intervención principal de AI-03 es `java:S1192`, issue #69.

### 3.3. Trazabilidad y configuración

- Relacionar issue, rama, commit, revisión, verificación e integración.
- Utilizar PR para integrar cambios cuando corresponda.
- Mantener GitHub Projects alineado con el trabajo real.
- Identificar la versión recuperable.

Los escaneos se lanzaron desde la rama local `Development`, aunque SonarQube presenta `main`. Esto no demuestra que se analizara una rama Sonar distinta.

### 3.4. Seguridad básica

- No incluir credenciales reales ni tokens en el repositorio.
- Revisar las vulnerabilidades detectadas.
- No desplegar ni ejecutar credenciales de prueba en producción.

SonarQube registró dos incidencias Blocker en `DataInitializer.java` en estado `Confirmed` en la medición del 21/12/2026. La clase se eliminó de `Development` en el commit `5a70b70` (21/12/2026) y la eliminación está también en `Release`. El análisis final registra 0 Security Issues y 0 Security Hotspots, con Quality Gate `PASSED`; no consta el estado individual `Fixed` de las dos incidencias históricas. Las contraseñas de prueba siguen en el historial de Git y no deben reutilizarse.

### 3.5. Usabilidad mínima

Los flujos principales, formularios, errores y resultados deben poder demostrarse desde una versión recuperable del proyecto.

### 3.6. Evidencias de cumplimiento en el cierre

| Objetivo | Evidencia | Pendiente |
|---|---|---|
| Fiabilidad | Último análisis: 0 Reliability Issues, rating A | Verificar arranque desde limpio |
| Mantenibilidad | Rating A, 0,0 % de duplicación, 31 incidencias abiertas | Triaje de las 31 incidencias |
| Trazabilidad | Issues y commits de la sección 5.7; revisión del análisis registrada | Capturas, registro de revisión y correspondencia del árbol analizado con el commit posterior |
| Seguridad | 0 Security Issues, rating A, 0 Security Hotspots | Las contraseñas antiguas siguen en el historial de Git |

## 4. Problemas, limitaciones y aspectos pendientes

| Aspecto | Tipo | Acción prevista | Responsable | Estado |
|---|---|---|---|---|
| README y recuperación | Documentación | Revisión final de instrucciones | Andrés Alejandro Rojas Cardona / Mario Sierra Iniesta | Revisión final pendiente |
| Línea base S8 | Evidencia | Recuperar la captura original y el commit analizado | Mario Sierra Iniesta | Valores anotados; sin captura |
| Contraseñas de prueba de `DataInitializer.java` | Seguridad | No reutilizarlas; siguen en el historial de Git | Equipo | Clase eliminada; 0 Security Issues en el último análisis |
| Configuración de base de datos sin valores por defecto para URL y usuario (`5f5f49b`, `Development`) | Recuperación | Documentar las variables de `.env` y probar desde un clon limpio | Equipo | Pendiente |
| Issue #62 en `Todo` en GitHub Projects con sus nueve subissues completadas | Trazabilidad | Revisar y actualizar el tablero | Equipo | Pendiente |
| `main` sin actualizar desde el 04/12/2026 | Configuración | Decidir cómo llevar `Release` a producción | Equipo | Pendiente |
| Comparación histórica Sonar | Calidad | Registrar SHA, perfil y gate en cada análisis | Equipo | Parcial |
| Reglas desactivadas entre las dos configuraciones del perfil | Evidencia | Consultar el Changelog de SonarQube | Equipo | Confirmado: dos reglas de mantenibilidad desactivadas el 22/12/2026 a las 10:32; capturas incorporadas en 5.2 |
| Capturas del último análisis | Evidencia | Guardarlas en `docs/quality/` | Equipo | Incorporadas en 5.4; captura de la línea base S8 aún pendiente |
| Evidencias originales de AI-03 | Documentación | Enlazar prompt, plan, PR y pruebas | Andrés Alejandro Rojas Cardona | Parcial |
| Auditoría S10 | Verificación | Clonar y ejecutar versión final desde limpio | Equipo | Pendiente; no hay registro de clon limpio |

- **Captura de la medición posterior:** `docs/quality/image.png` (añadida el 21/12/2026).
- **Commit asociado por el equipo a esa captura:** `84408d5e42681ea9e534d0a80ae20d349fa7a863` (21/12/2026).
- **Commit de inicio del trabajo con Sonar:** `3357619e3c27f8c5b754ac0b95bf60c664938822`.

## 5. Deuda técnica conocida y seguimiento de SonarQube

### 5.1. Línea base de Sonar registrada en S8

- **Fecha registrada:** 14/12/2026, 11:58; no validada directamente en la captura.
- **Rama local:** `Development`; **rama mostrada:** `main`.
- **Versión analizada:** sin confirmar. El commit `3357619e` (14/12/2026, 11:39) es compatible por fecha.
- **Quality Gate:** `Software&Solutions`, `FAILED`.

| Indicador histórico | Valor anotado |
|---|---:|
| Code Smells globales | 481 |
| Cobertura de condiciones | 37,8 % |
| Nuevas incidencias | 6 |

Son registros de otra medición/configuración y **no deben compararse directamente** con los resultados posteriores.

### 5.2. Quality Profile

| Lenguaje | Perfil |
|---|---|
| Java | `Software&Solutions` |
| XML | `Sonar way` |

El perfil Java es predeterminado, personalizado y no hereda de `Sonar way`.

![alt text](image-7.png)

| Reglas | Configuración anterior | Configuración final |
|---|---:|---:|
| Activas | 606 | 604 |
| Inactivas | 40 | 42 |
| Sobrescritas | 0 | 0 |

| Calidad del software | Activas antes | Inactivas antes | Activas al final | Inactivas al final |
|---|---:|---:|---:|---:|
| Security | 30 | 2 | 30 | 2 |
| Reliability | 165 | 2 | 165 | 2 |
| Maintainability | 382 | 35 | 380 | 37 |

| Categoría Clean Code (final) | Activas | Inactivas |
|---|---:|---:|
| Consistency | 103 | 23 |
| Intentionality | 396 | 16 |
| Adaptability | 54 | 1 |
| Responsibility | 15 | 1 |

El perfil tiene cinco reglas de `Sonar way` no incluidas. Las sumas por calidad o categoría no coinciden con los totales del perfil; se anotan tal como se registraron. El Changelog confirma que el 22/12/2026 a las 10:32 se desactivaron `URIs should not be hardcoded` y `The members of an interface or class declaration should appear in a pre-defined order`, ambas de mantenibilidad. El análisis final de las 10:46 registra el evento de actualización del perfil con dos reglas desactivadas.

![alt text](image-6.png)

La diferencia entre configuraciones (606 a 604 reglas activas; 40 a 42 inactivas; 0 sobrescritas en ambas) coincide con esas desactivaciones. Por ello, parte de la variación en las incidencias de mantenibilidad podría deberse al perfil y no al código; no se atribuye toda la mejora al código.

El equipo documentó la desactivación de `java:S1120` (indentación), `java:S1106` (llaves), `java:S1451` (cabecera de licencia) y `java:S112` (excepciones genéricas). Las capturas generales del perfil no confirman individualmente cada estado. También se registró una activación de reglas de mantenibilidad el 15/12/2026, pendiente de evidencia individual. Desactivar una regla no equivale a corregir su código. En el caso de `java:S1451`, además, el commit `dd62d8a` (#80) añadió cabeceras a los archivos; falta confirmar en el Changelog el estado final de la regla.

### 5.3. Quality Gate

**Gate final:** `Software&Solutions`, predeterminado y compatible con *Clean as You Code*. Condiciones sobre **código nuevo**:

| Métrica | Condición de aceptación |
|---|---|
| New Issues | 0 |
| Security Hotspots Reviewed | 100 % |
| Coverage | ≥ 75 % |
| Duplicated Lines | ≤ 3 % |
| Maintainability Rating | A |
| Blocker Issues | 0 |
| Critical Issues | 0 |

La captura de medidas mostraba un umbral de **≤ 50 New Issues**, mientras que la captura posterior de configuración establece **0**. No se ha podido verificar cuándo cambió la configuración ni si ambas capturas corresponden al mismo gate efectivo. **El último análisis cumple el Quality Gate (`PASSED`).** La diferencia en New Issues no implica que las demás condiciones se endurecieran. No se deben presentar las antiguas condiciones globales (5 Code Smells y 70 % de cobertura de condiciones) como condiciones actuales.

### 5.4. Mediciones de SonarQube

#### Medición anterior (21/12/2026)

Medición del 21/12/2026, anterior a la eliminación de `DataInitializer.java`. El equipo la asocia al commit `84408d5`.

![Medición posterior de código nuevo](image.png)

**Código nuevo:**

| Indicador | Valor observado | Umbral mostrado |
|---|---:|---:|
| New Issues | 7 | ≤ 50 |
| New Blocker Issues | 2 | 0 |
| Coverage | 87,8 % | ≥ 75 % |
| Duplications | 0,0 % | ≤ 3 % |
| Accepted Issues | 0 | — |
| Security Hotspots | 0 | — |

**Quality Gate:** `FAILED`, con una condición fallida: dos Blocker nuevos.

**Código global:**

| Indicador | Valor observado |
|---|---:|
| Security Issues | 2 |
| Reliability Issues | 0 (rating A) |
| Maintainability Issues | 37 (rating A) |
| Coverage | 80,9 % |
| Duplications | 0,0 % |
| Security Hotspots | 0 |
| Accepted Issues | 0 |

Las 37 incidencias de mantenibilidad se desglosan en 2 de impacto alto, 21 medio y 14 bajo. Las métricas globales y de código nuevo no se mezclan.

#### Análisis final S10

Análisis ID `5e3ffa2b-f28d-4d1e-b417-1e6d83ad9464`, ejecutado el **22/12/2026 a las 09:46:52 UTC (10:46:52, hora española)**. Versión `0.0.1-SNAPSHOT`; perfil Java `Software&Solutions`; CI detectada: `undetected`; revisión Git registrada por SonarQube: `44c6b3b7d177be2b238177bfc8eb1d04a7d167f0`. El análisis inmediatamente anterior, a las 10:20:56 hora española, registró la misma revisión. Las capturas finales están archivadas en este directorio y se insertan a continuación. El periodo de código nuevo comienza el 03/12/2026.

![Identificación del análisis final](image-5.png)
El análisis se ejecutó después de modificar el código de #102 y antes de crear el commit `8fef487f5083bef77d6f0d468a14ad182b7faf1c`. Por tanto, `44c6b3b7d177be2b238177bfc8eb1d04a7d167f0` es la revisión Git registrada por SonarQube, no el commit de corrección. El equipo confirma que había cambios locales sin confirmar al ejecutar el análisis. El SHA por sí solo no demuestra que el árbol analizado equivalga exactamente al commit posterior ni que el análisis excluyera la corrección. Para demostrar inequívocamente el gate del commit final quedaría ejecutar un análisis desde ese commit con árbol limpio; está fuera del alcance de esta actualización.

**Quality Gate: `PASSED`.**
![Condiciones del Quality Gate](image-2.png)

![Resumen global del análisis final](image-1.png)

![Métricas de código nuevo](image-3.png)

| Código nuevo | Valor |
|---|---:|
| New Issues | 0 |
| Accepted Issues | 0 |
| Coverage (sobre 335 líneas nuevas) | 87,1 % |
| Duplications | 0,0 % |
| Security Hotspots | 0 |

![Métricas globales](image-4.png)

| Código global | Valor |
|---|---:|
| Security Issues | 0 (rating A) |
| Reliability Issues | 0 (rating A) |
| Maintainability Issues | 31 (rating A) |
| Coverage | 79,9 % |
| Duplications | 0,0 % |
| Security Hotspots | 0 |
| Accepted Issues | 0 |

Las 31 incidencias de mantenibilidad se distribuyen en 1 de impacto alto, 19 medio y 11 bajo.

### 5.5. Evolución de las vulnerabilidades y decisión del equipo

Estado en la medición del 21/12/2026:

| Archivo | Línea | Mensaje | Severidad | Estado |
|---|---:|---|---|---|
| `DataInitializer.java` | 32 | Revoke and change this password, as it is compromised. | Blocker | Confirmed |
| `DataInitializer.java` | 38 | Revoke and change this password, as it is compromised. | Blocker | Confirmed |

Eran, según el equipo, contraseñas de prueba. Inicialmente se decidió posponer su corrección (registrado en GitHub Projects). Después se eliminó la clase (`5a70b70`, 21/12/2026). El análisis final muestra **0 Security Issues** (antes 2), lo que es coherente con esa eliminación. No consta el estado individual de cada incidencia en SonarQube. Las contraseñas siguen en el historial de Git.

### 5.6. Deuda técnica pendiente

| Deuda | Motivo | Prioridad | Acción futura |
|---|---|---|---|
| Importación de Tailwind pendiente de optimización | Frontend en evolución | Baja | Incorporar únicamente utilidades necesarias |
| Hallazgo histórico `java:S112` en `SecurityConfig.java` | Regla desactivada | Media | Reevaluar el perfil y el código |
| Contraseñas de prueba en el historial de Git | La clase se eliminó, el historial se conserva | Media | No reutilizarlas en ningún sistema |
| Refactorización de `HomeController.register` solo en `Release` (`8fef487`) | No está en `Development` | Media | Llevar el cambio a `Development` |
| 31 incidencias abiertas de mantenibilidad (1 alta, 19 medias, 11 bajas) | Pendientes de triaje | Alta para la de impacto alto; media para el resto | Priorizar por impacto, regla y riesgo |

### 5.7. Deuda resuelta y correcciones en seguimiento

**`java:S1192`: 13 incidencias `Fixed`** en SonarQube.

| Archivo | Incidencias Fixed |
|---|---:|
| `BookingController.java` | 4 |
| `HomeController.java` | 4 |
| `PropertyController.java` | 1 |
| `DataInitializer.java` | 2 |
| `UserService.java` | 2 |
| **Total** | **13** |

Todas aparecen como Code Smell, Maintainability, Critical, Adaptability. Las **seis** de `BookingController.java` y `DataInitializer.java` corresponden al issue [#69](https://github.com/Aarc0/Software-Solutions/issues/69), documentado en AI-03; commit registrado: `ba06175bfeefd94133dca3fa726c9e9cd6dcfbf9`. Las otras siete son correcciones adicionales (`70d21ab` y `70a3c82`).

| Regla | Archivos | Tratamiento y commit | Estado |
|---|---|---|---|
| `java:S6809` | `UserService.java`, `BookingService.java` | Evitar llamadas internas a métodos `@Transactional` (`39424e1`, #82) | Corregido en código; falta confirmar Fixed |
| `java:S4248` | `BookingController.java` | Reutilizar patrones regex compilados (`3552ea4`, #83) | Corregido en código; falta confirmar Fixed |
| `java:S1075` | `HomeController.java` | Justificación de `/listaDeseos` como ruta interna estable | Justificación registrada; Confirmed |
| Fallo de login | `SecurityConfig.java` | Corrección funcional registrada por el equipo | Corregido según registro previo |

#### Registro de seguimiento de las issues de calidad

Issue principal: [#62 — Análisis de calidad con Sonar](https://github.com/Aarc0/Software-Solutions/issues/62), en `Todo` en GitHub Projects. Sus nueve subissues aparecen completadas. El estado de GitHub es el facilitado por el equipo y no implica `Fixed` en SonarQube.

| Issue | Regla | Problema | Tratamiento | Commit | Estado GitHub | Estado SonarQube | Evidencia |
|---|---|---|---|---|---|---|---|
| #68 | Por identificar | Vulnerabilidades de seguridad | Pendiente de documentar | Pendiente | Completada | Pendiente; el global final es 0 Security Issues | Pendiente |
| #69 | `java:S1192` | Literales duplicados | Constantes | `ba06175`; adicionales `70d21ab`, `70a3c82` | Completada | 13 Fixed (6 de `ba06175`) | AI-03 y diff |
| #75 | `java:S1166` | Tratamiento de excepciones | Pendiente de documentar | Pendiente | Completada | Pendiente | Pendiente |
| #80 | `java:S1451` | Cabecera de licencia | Cabeceras añadidas; regla registrada como desactivada | `dd62d8a` | Completada | Pendiente | Diff |
| #82 | `java:S6809` | Llamadas internas a métodos `@Transactional` | Helpers privados | `39424e1` | Completada | Pendiente de confirmar Fixed | Diff |
| #83 | `java:S4248` | Expresiones regulares recompiladas | Patrones reutilizables | `3552ea4` | Completada | Pendiente de confirmar Fixed | Diff |
| #86 | `java:S5852` | Riesgo de denegación de servicio por regex | Probable: eliminación de la validación regex, sin referencia a la issue | `2038187` (asociación sin confirmar) | Completada | Pendiente | Diff y `docs/decisions/README.md` |
| #93 | `java:S1075` | Ruta `/listaDeseos` fija en el código | Justificada como ruta interna estable | `a634534` (documental) | Completada | Último estado anotado: Confirmed | Diff del plan |
| #102 | `java:S1541` | Complejidad ciclomática de `HomeController.register` | Validaciones extraídas a métodos privados y tests ampliados | `8fef487` | Completada (según GitHub/equipo) | No confirmado individualmente; el análisis global previo al commit pasó el gate | Diff y análisis final; correspondencia exacta del árbol pendiente |

#### Última corrección registrada

`8fef487f5083bef77d6f0d468a14ad182b7faf1c` (22/12/2026, 10:50) es el commit posterior de #102, con mensaje `fix: fix rule java:S1541. Closes #102`. Modifica `HomeController.java` y `RegistrationControllerMvcTest.java`. Está en `origin/Release` y no en `Development` ni en `main`. SonarQube registró `44c6b3b7d177be2b238177bfc8eb1d04a7d167f0`; el análisis ocurrió antes del commit, mientras había modificaciones locales. No se afirma que SonarQube analizara directamente `8fef487`, ni puede probarse solo con el SHA si el árbol era equivalente.

### 5.8. Evolución de la calidad

| Indicador | Línea base S8 (14/12) | Medición anterior (21/12) | Análisis final S10 |
|---|---:|---:|---:|
| Quality Gate | FAILED | FAILED | PASSED |
| New Issues | 6 | 7 | 0 |
| New Blocker Issues | No registrado | 2 | No consta; gate cumplido (máximo 0) |
| Code Smells / Maintainability Issues | 481 Code Smells | 37 issues | 31 issues |
| Security Issues | No registrado | 2 | 0 |
| Reliability Issues | No registrado | 0 | 0 |
| Cobertura de condiciones | 37,8 % | No registrada | No registrada |
| Cobertura global | No registrada | 80,9 % | 79,9 % |
| Cobertura de código nuevo | No registrada | 87,8 % | 87,1 % |
| Duplicación global | 0,0 % | 0,0 % | 0,0 % |

Entre el 21/12 y el análisis final, el gate pasó de `FAILED` a `PASSED`, las nuevas incidencias de 7 a 0, las de seguridad de 2 a 0 y las de mantenibilidad de 37 a 31. La cobertura bajó: global de 80,9 % a 79,9 % y en código nuevo de 87,8 % a 87,1 %. La duplicación se mantuvo en 0,0 %. Además de los cambios de código, el perfil registró dos reglas de mantenibilidad desactivadas a las 10:32, antes del análisis final de las 10:46, por lo que la variación de mantenibilidad puede reflejar ambos factores. El gate final fue `PASSED`.

La línea base usa otras métricas y configuración, así que 481 Code Smells no se compara directamente con 31 issues. Los cambios del Quality Profile impiden atribuir toda la mejora de mantenibilidad al código. Quedan **31 incidencias globales abiertas**.

## 6. Criterios de revisión actuales

- [x] Problema o requisito identificado y alcance definido.
- [x] Revisión humana de la propuesta del agente en el Hito 3.
- [x] Verificación Maven y Sonar del issue #69.
- [x] Decisiones de deuda documentadas.
- [x] Quality Gate `PASSED` en el último análisis.
- [x] Capturas finales archivadas; SHA registrado por SonarQube: `44c6b3b7d177be2b238177bfc8eb1d04a7d167f0` (la rama no se confirma en el dato de análisis disponible).
- [x] Auditoría final desde entorno limpio documentada.

Estas marcas se refieren a la intervención descrita, no a todas las PR del repositorio.

## 7. Acciones antes de la entrega final

| Acción | Responsable | Estado |
|---|---|---|
| Revisar README | Mario Sierra Iniesta / Andrés Alejandro Rojas Cardona | Revisión final pendiente |
| Cerrar Hito 1 y AI-01 | Equipo | Realizado según registro previo |
| Actualizar modelos/diagramas | Equipo | Realizado según registro previo |
| Corrección issue #69 | Andrés Alejandro Rojas Cardona | Realizada |
| Verificar `java:S1192` | Equipo | 6 del issue #69 y 13 en total, Fixed |
| Completar evidencias AI-03 | Equipo | Parcial |
| Revisar las 31 incidencias de mantenibilidad | Equipo | Pendiente |
| Actualizar el estado del issue #62 | Equipo | Pendiente |
| Llevar `8fef487` a `Development` | Equipo | Pendiente |
| Analizar la versión final en Sonar | Equipo | `PASSED` en análisis previo al commit de #102; la equivalencia del árbol con `8fef487` no está demostrada |
| Identificar versión final y auditarla | Equipo | Pendiente; falta auditoría desde clon limpio |

## 8. Preparación para auditoría S10

### 8.1. Recuperación

Comprobar clonación, rama y commit final, requisitos del entorno, compilación, tests y arranque desde una instalación limpia. En `Development` (`5f5f49b`) hay que definir `DB_URL` y `DB_USERNAME`, que ya no tienen valor por defecto.

### 8.2. Verificación técnica

Ejecutar `./mvnw clean verify sonar:sonar` y conservar resultado, fecha y SHA de la versión final.

| Evidencia de auditoría | Referencia | Estado |
|---|---|---|
| Quality Gate, métricas y perfil finales | Secciones 5.2 a 5.4 | Registrados con capturas archivadas en el documento |
| Medición anterior | [`image.png`](image.png) | Archivada |
| Issues y commits | Sección 5.7 | Parcial |
| Análisis Sonar final | ID, fecha, versión, revisión Git y capturas registrados en 5.4 | Análisis realizado antes del commit posterior `8fef487`; equivalencia exacta no demostrada |
| `./mvnw clean verify sonar:sonar` desde clon limpio sobre el commit final | Log, fecha y SHA | Pendiente |
| Arranque desde clon limpio | Registro de la prueba | Pendiente |

### 8.3. Trazabilidad

Se ha mantenido una traza en las issues del GitHub Project y sus subissues asociadas.

![Issues de calidad en GitHub Projects](image-8.png)

![Subissues asociadas](image-9.png)

### 8.4. Limitaciones reconocidas

31 incidencias de mantenibilidad abiertas; estados individuales de varias incidencias históricas sin confirmar; captura de la línea base S8 por recuperar; el análisis final registra `44c6b3b7d177be2b238177bfc8eb1d04a7d167f0` pero se hizo antes de crear el commit posterior `8fef487` y no se demuestra la equivalencia exacta del árbol; dos reglas de mantenibilidad desactivadas el 22/12/2026 a las 10:32; comparaciones históricas afectadas por cambios de configuración; evidencias originales del agente sin enlazar; auditoría desde clon limpio pendiente.

## 9. Revisión del plan

Actualizar cuando cambien alcance, deuda, reglas, gate, pruebas, métricas o estado de incidencias.

- **Próxima revisión:** auditoría S10.
- **Responsables:** Mario Sierra Iniesta y Andrés Alejandro Rojas Cardona.
- **Objetivo:** alinear documentos y evidencias con la versión final.

## 10. Resumen

El proyecto prioriza fiabilidad, mantenibilidad y trazabilidad. El análisis `5e3ffa2b-f28d-4d1e-b417-1e6d83ad9464`, de 22/12/2026 a las 10:46:52 (hora española), registró la revisión Git `44c6b3b7d177be2b238177bfc8eb1d04a7d167f0` y **cumple el Quality Gate** (`PASSED`), con 0 nuevas incidencias, 0 incidencias de seguridad y fiabilidad, **79,9 % de cobertura global**, **87,1 % en código nuevo** y **0,0 % de duplicación**. Se realizó antes del commit posterior `8fef487` de #102, con cambios locales sin confirmar; la equivalencia exacta del árbol analizado con dicho commit no se puede demostrar solo con el SHA. Quedan **31 incidencias de mantenibilidad** (1 alta, 19 medias y 11 bajas), por lo que la deuda no está cerrada. Parte de la evolución puede deberse a cambios del Quality Profile. Las capturas finales están incorporadas; aún faltan la captura de la línea base S8, la auditoría desde un clon limpio y evidencias pendientes de las issues.
