# AI-03 — Hito 3 · Mantenimiento de la calidad con IA agéntica

> **Ingeniería del Software II · Laboratorio 2026-2027**
>
> Esta ficha documenta el **Hito 3 de IA agéntica**, centrado en una intervención de mantenimiento de la calidad sobre código existente.
>
> El hito parte de la **línea base de calidad y las incidencias priorizadas en S8**, se desarrolla principalmente durante **S9 (mantenimiento, evolución y refactorización)** y deja evidencias preparadas para su **auditoría y cierre en S10**.
>
> El objetivo no es “poner Sonar en verde”, sino demostrar que el equipo **selecciona un problema real, realiza un diagnóstico humano previo, contrasta después la propuesta del agente, aprueba conscientemente una intervención, la verifica mediante regresión y compara evidencias antes/después**.

---

## 1. Identificación

- **Equipo / empresa:**  Software & Solutions
- **Integrantes:**  
  - Andrés Alejandro Rojas Cardona
  - Mario Sierra Iniesta
  - Aitor Vadillo Sanchez
  - Miguel Romo Serrano
  - Pablo Calderon Bermejo
- **Repositorio:**  
  - https://github.com/Aarc0/Software-Solutions
- **Rama de trabajo:**  
  - `Development` (rama donde se realizó la mayor parte del trabajo de la ficha; su edición se inició en `test/62-Analisis-calidad-sonar`).
- **Commit / versión de partida:** 
  - El trabajo con Sonar se inició en `3357619e3c27f8c5b754ac0b95bf60c664938822` (`Añadido analisis con Sonar`). El código correspondiente a la captura de la línea base está en `84408d5e42681ea9e534d0a80ae20d349fa7a863`.
- **Problema de calidad / deuda / issue documentada:**
  - `Java:S1192`, corregida en el issue [#69](https://github.com/Aarc0/Software-Solutions/issues/69). La incidencia `Java:S112` que aparecía en la línea base se conserva como antecedente: el equipo indica que su regla está desactivada y no se toma como candidata vigente.
- **Regla Sonar, métrica o referencia asociada, si procede:**  
  - `Java:S1192` — evitar duplicar literales de String.
- **Quality Profile activo:**  
  - Perfil_AlquilaYa
  - Sonar way
  
- **Quality Gate aplicado:**  
  - Software&Solutions
- **Responsable principal del Hito 3:**  
  - Andrés Alejandro Rojas Cardona
- **Participantes y contribución de cada uno:**  

---

## 2. Punto de partida y selección del objetivo

> Completar antes de pedir al agente una propuesta de intervención.

### Evidencia de partida

- **Referencia en `docs/quality/quality-plan.md`:**
  - El plan recoge los objetivos de fiabilidad y mantenibilidad (secciones 3.1 y 3.2) y la línea base de S8.
- **Línea base Sonar utilizada:**  
  - El análisis se lanzó desde la rama local `Development`. En la interfaz web de Sonar, el análisis aparece bajo la rama `main`. Se registra esta diferencia tal como se observó; la rama mostrada por el dashboard no permite atribuir por sí sola el análisis a una rama Sonar distinta. La ficha se empezó en `test/62-Analisis-calidad-sonar` y se desarrolló principalmente en `Development`; esto describe la historia documental, no la rama que Sonar identifica.
  - El commit del código correspondiente a la captura es `84408d5e42681ea9e534d0a80ae20d349fa7a863`, según la confirmación del equipo. `3357619e3c27f8c5b754ac0b95bf60c664938822` (`Añadido analisis con Sonar`) identifica el cambio donde se empezó a trabajar con Sonar, no el código de la captura.
- **Fecha del análisis:**  
  - `14/12/2026 a las 11:58`.
- **Rama / commit analizado:**  
  - Lanzamiento local: `Development`. Rama que muestra el dashboard: `main`. Commit del código de la captura: `84408d5e42681ea9e534d0a80ae20d349fa7a863`.
- **Quality Profile activo:**  
  - `Software&Solutions` para Java. Sonar también indica que el perfil recibió cambios el 15/12/2026.
- **Regla asociada a la intervención documentada:**
  - `Java:S1192`, registrada en el issue #69 y corregida en `BookingController.java` y `DataInitializer.java`. Esta incidencia ya está cerrada; no se presenta como trabajo pendiente.
- **Quality Gate aplicado:**  
  - `Software&Solutions`.
- **Estado del Quality Gate:** FAIL  
  - En la medición global documentada previamente constan tres condiciones fallidas. Una captura posterior de la pestaña `New Code` muestra una condición fallida; ver el registro actualizado en `docs/quality/quality-plan.md`.
- **Condición(es) del Quality Gate relevantes para el análisis, si procede:**  
  - Código nuevo: `6 New Issues > 0`, fallida.  
  - Código global: `481 Code Smells > 5`, fallida.  
  - Código global: `37.8% Condition Coverage < 70.0%`, fallida.
  - Captura posterior, pestaña `New Code`: `2 New Blocker Issues > 0` (fallida); 7 New issues ≤ 50, coverage 87.8% ≥ 75.0%, duplications 0.0% ≤ 3.0% y 0 Security Hotspots. Estos valores corresponden a código nuevo y no sustituyen las métricas globales anteriores. La captura no muestra fecha absoluta, rama ni SHA, aunque el equipo la asocia al commit `84408d5e42681ea9e534d0a80ae20d349fa7a863`.
  - La captura de configuración del gate muestra condiciones de *Clean as You Code* para código nuevo: Issues > 0; Security Hotspots Reviewed < 100 %; Coverage < 75,0 %; Duplicated Lines > 3,0 %; Maintainability Rating peor que A; Blocker Issues > 0; y Critical Issues > 0. Como no muestra fecha, no se puede confirmar si esa configuración corresponde a la medición anterior. La diferencia respecto a `7 New issues ≤ 50` queda anotada, sin asumir que ambas capturas usaron la misma configuración.
- **Incidencia histórica de la línea base:**
  - `Java:S112` en `SecurityConfig.java`, por declarar `throws Exception`. El equipo informa que la regla está desactivada en el perfil actual; por tanto, el hallazgo de aquella línea base no se usa como candidata actual. El proyecto mostraba aproximadamente `1.4k` líneas de código y `0.0%` de duplicación.
- **Archivo / componente afectado:**  
  - Para `Java:S1192`: `BookingController.java` y `DataInitializer.java`, según el issue #69.

- **Evidencia visual:** `docs/quality/image.png`; sus valores y límites visibles de `New Code` están registrados en `docs/quality/quality-plan.md`. El equipo asocia la captura al commit `84408d5e42681ea9e534d0a80ae20d349fa7a863`. La captura no muestra la rama ni fecha absoluta; Sonar muestra `main` en su interfaz.

![alt text](image.png)

### Motivo de selección

- **Qué problema se observa:**  
  - En `BookingController.java` y `DataInitializer.java` se repetían literales String, patrón detectado por `Java:S1192`.
- **Por qué es relevante para el producto:**  
  - Centralizar esos valores evita divergencias accidentales y facilita mantener los nombres de vistas, campos o mensajes repetidos.
- **Por qué se prioriza ahora:**  
  - El issue #69 concreta las clases afectadas y el criterio de aceptación: crear constantes para los Strings repetidos.
- **Qué impacto puede tener si no se trata:**  
  - Mantener copias de un mismo literal puede provocar inconsistencias cuando se cambie un valor.
- **Por qué su alcance es adecuado para el Hito 3:**  
  - El issue #69 limita la intervención a constantes en las clases identificadas. Esta ficha registra el caso como corrección cerrada; las secciones de diagnóstico humano, análisis del agente y comparación deben completarse únicamente con evidencias reales de ese proceso.

### Comprensión de Quality Profile y Quality Gate

#### Reglas desactivadas por decisión del equipo

El equipo decidió retirar estas reglas del Quality Profile para reducir el peso de avisos de formato y cabeceras en el triaje actual. Esto expresa una prioridad local del proyecto; no significa que las reglas sean inválidas ni que sus hallazgos carezcan de importancia en cualquier contexto. Si cambian las convenciones del proyecto o el objetivo de calidad, se puede revisar la decisión.

| Regla | Aspecto que comprueba, según la configuración revisada | Motivo documentado por el equipo |
|---|---|---|
| `java:S1120` | Indentación consistente del código fuente | Se decidió no priorizar estas incidencias de formato frente a otros problemas de calidad en el triaje actual. |
| `java:S1106` | Posición de llaves `{` | Se decidió no priorizar estas incidencias de formato frente a otros problemas de calidad en el triaje actual. |
| `java:S1451` | Presencia de cabecera de copyright/licencia en los archivos fuente | El equipo no considera necesaria esa cabecera para el alcance y las convenciones actuales del proyecto. |

La captura/evidencia del perfil debe confirmar que estas reglas están desactivadas y la fecha efectiva del cambio. La línea base previa puede contener incidencias detectadas antes de la modificación del perfil.

> El equipo debe identificar y comprender la configuración de calidad que se está aplicando al proyecto. No es obligatorio modificar el Quality Profile ni el Quality Gate, pero sí saber interpretar su función y justificar cualquier cambio realizado.

- **Quality Profile activo:**  
  - `Software&Solutions` para Java.
- **Lenguaje(s) al que se aplica:**  
  - Java.
- **Regla relevante para la intervención documentada:**
  - `Java:S1192`, aplicada a los literales repetidos del issue #69. La regla `Java:S112` de la línea base no se considera una regla activa del perfil actual, según la información del equipo.
- **¿Se ha revisado alguna regla concreta del perfil?:** 
  - Sí  
- **Regla(s) revisada(s) y motivo:**  
  - `Java:S1192`, para localizar literales repetidos en las clases incluidas en el issue #69 y centralizarlos en constantes.
- **Quality Gate aplicado:**  
  - `Software&Solutions`.
- **Condición(es) principales del Quality Gate:**  
  - Como máximo `0` nuevos issues; como máximo `5` Code Smells globales; cobertura de condiciones global mínima del `70.0%`.
- **Estado del Quality Gate en la línea base:** FAIL  
  - El dashboard muestra `Failed` con tres condiciones incumplidas en la medición consultada.
- **¿Qué condición ha fallado, si procede?:**  
  - Han fallado `6` nuevos issues frente al máximo `0`, `481` Code Smells frente al máximo `5` y `37.8%` de cobertura frente al mínimo `70.0%`.
- **Interpretación del equipo:**  
  - El Quality Profile determina las reglas activas; el Quality Gate evalúa si el código cumple sus condiciones. `Java:S1192` se documenta como una incidencia corregida. La desactivación de `Java:S112` y de las reglas enumeradas arriba se registra como una decisión de perfil y no como evidencia de que los problemas asociados hayan sido corregidos. El estado FAIL no debe resolverse modificando reglas o umbrales solo para obtener un resultado verde.
- **¿Se ha modificado el Quality Profile o el Quality Gate?:** Si  
- **Si se ha modificado, qué se ha cambiado y por qué:**  
  - Perfil: el 15/12/2026 se activaron reglas de mantenibilidad (complejidad de métodos, tamaño de lambdas y `switch`, `else` final, excepciones comprobadas, entre otras), después del análisis de línea base. Motivo: reforzar el objetivo 3.2 del QUALITY_PLAN (métodos y clases con responsabilidades acotadas).

> **Recordatorio:** el **Quality Profile** define qué reglas se aplican al análisis; el **Quality Gate** define qué condiciones debe cumplir el resultado para considerarse aceptable. No deben modificarse únicamente para “obtener verde”.

### Adecuación de la intervención documentada

El issue #69 ya figura como cerrado. Se conserva como intervención de calidad completada; no como candidata pendiente. Esta ficha no debe afirmar que la intervención se realizó con IA agéntica hasta completar las secciones de diagnóstico humano, análisis del agente, decisión y evidencias con el registro real del trabajo.

- [x] Está respaldado por una evidencia real de calidad.
- [x] La causa puede localizarse y comprenderse.
- [x] El cambio previsto tiene un alcance acotado.
- [x] No exige añadir funcionalidad innecesaria.
- [x] Requiere una decisión técnica justificable.
- [x] Su efecto puede comprobarse mediante pruebas.
- [x] Permite comparar evidencia de calidad antes/después.

---

## 3. Diagnóstico humano previo

> Esta sección debe completarse **antes de solicitar el análisis del agente**.

### Comprensión del problema

- **Qué significa la issue / métrica / deuda:**  
- **Causa probable:**  
- **Código o responsabilidades implicadas:**  
- **Comportamiento funcional que debe conservarse:**  
- **Riesgo técnico actual:**  
- **Impacto estimado en mantenibilidad / fiabilidad / seguridad / otro:**  

### Alternativas consideradas por el equipo

| Alternativa | Ventajas | Inconvenientes / riesgos | Verificación necesaria |
|---|---|---|---|
|  |  |  |  |
|  |  |  |  |
|  |  |  |  |

### Propuesta humana inicial

1.  
2.  
3.  

**Alternativa preferida inicialmente:**  

**Justificación:**  

---

## 4. Contexto proporcionado al agente

- [ ] Repositorio abierto.
- [ ] Rama correcta.
- [ ] `AGENTS.md` y skills aplicables.
- [ ] `docs/quality/quality-plan.md`.
- [ ] Evidencia de Sonar / issue / métrica seleccionada.
- [ ] Quality Profile activo y reglas relevantes.
- [ ] Quality Gate aplicado y condición(es) relevantes.
- [ ] Código afectado y contexto necesario.
- [ ] Pruebas existentes relacionadas.
- [ ] Diagnóstico humano ya realizado.

**Herramienta / agente:**  
**Entorno:**  
**Modelo, si procede:**  

### Prompt principal

```text
[Incluir el prompt utilizado o una versión resumida fiel.]
```

> El prompt debe pedir análisis y alternativas antes de modificar archivos, y debe exigir aprobación humana previa a cualquier implementación.

---

## 5. Análisis y propuesta del agente

### Interpretación del problema

- **Qué regla / problema identifica:**  
- **Por qué aparece según el agente:**  
- **Impacto real que atribuye:**  
- **Relación con el contexto del proyecto:**  
- **Relación con `docs/quality/quality-plan.md`:**
- **Relación con el Quality Profile y las reglas activas:**  
- **Relación con el Quality Gate, si procede:**  

### Alternativas propuestas

| Alternativa propuesta por el agente | Ventajas | Riesgos / inconvenientes | Pruebas sugeridas |
|---|---|---|---|
|  |  |  |  |
|  |  |  |  |
|  |  |  |  |

### Recomendación del agente

- **Opción recomendada:**  
- **Justificación:**  
- **Archivos que propone modificar:**  
- **Pruebas / regresión que propone ejecutar:**  

---

## 6. Comparación humano–agente y decisión aprobada

### Comparación de los análisis

| Aspecto | Diagnóstico humano | Análisis del agente | Coincidencia / diferencia |
|---|---|---|---|
| Causa |  |  |  |
| Impacto |  |  |  |
| Alternativas |  |  |  |
| Riesgos |  |  |  |
| Verificación |  |  |  |

### Revisión humana de la propuesta

- [ ] Coincidimos con la propuesta del agente.
- [ ] La modificamos antes de implementarla.
- [ ] La rechazamos y elegimos otra alternativa.
- [ ] Decidimos no intervenir y justificamos la deuda / posposición.

**Qué se acepta:**  

**Qué se modifica o rechaza:**  

**Justificación de la decisión:**  

### Plan final aprobado

1.  
2.  
3.  
4.  

### Límites de la intervención

- **Qué archivos / componentes se pueden modificar:**  
- **Qué queda fuera de alcance:**  
- **Qué comportamiento debe permanecer inalterado:**  
- **Qué comprobaciones son obligatorias antes de integrar:**  

---

## 7. Implementación o refactorización supervisada

### Tipo de mantenimiento

- [ ] Preventivo.
- [ ] Perfectivo.
- [ ] Refactorización orientada a calidad interna.
- [ ] Resolución de deuda técnica documentada.
- [ ] Otro:  

### Cambios realizados

| Archivo / componente | Cambio realizado | Motivo |
|---|---|---|
|  |  |  |
|  |  |  |
|  |  |  |

### Revisión del diff

- [ ] El cambio corresponde al problema seleccionado.
- [ ] No se ha ampliado innecesariamente el alcance.
- [ ] No se ha añadido funcionalidad no solicitada.
- [ ] El comportamiento observable esperado se mantiene.
- [ ] El equipo comprende el cambio realizado.
- [ ] No se han eliminado tests para facilitar el cambio.
- [ ] No se han debilitado aserciones o requisitos.
- [ ] No se han ocultado o suprimido issues solo para mejorar métricas.
- [ ] No aparecen archivos generados, temporales o ajenos.

### Problemas o ajustes durante la implementación

| Problema detectado | Decisión / corrección |
|---|---|
|  |  |
|  |  |

---

## 8. Pruebas de regresión y verificación

### Riesgo de regresión identificado

- **Qué podría romperse con la intervención:**  
- **Qué comportamiento debe protegerse:**  

### Pruebas existentes reutilizadas

-  
-  

### Pruebas añadidas o modificadas

| Prueba | Qué protege | Motivo |
|---|---|---|
|  |  |  |
|  |  |  |

### Ejecución reproducible

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean verify
```

- **Resultado de tests:**  
- **Resultado del build:**  
- **Número de tests, si procede:**  
- **Fallos / errores:**  
- **Observaciones:**  

### Evidencia de no regresión

- **Caso funcional relevante comprobado:**  
- **Resultado esperado:**  
- **Resultado obtenido:**  
- **Qué demuestra:**  

---

## 9. Nuevo análisis de calidad y comparación antes/después

### Ejecución de Sonar

```powershell
.\mvnw.cmd clean verify sonar:sonar
```

### Comparación

| Indicador | Antes | Después | Interpretación |
|---|---:|---:|---|
| Issue / regla seleccionada |  |  |  |
| Maintainability / deuda |  |  |  |
| Cobertura |  |  |  |
| Duplicación |  |  |  |
| Quality Profile |  |  |  |
| Quality Gate |  |  |  |
| Condición(es) relevantes del Quality Gate |  |  |  |
| Otro indicador relevante |  |  |  |

### Consistencia de la comparación

- **¿Se ha utilizado el mismo Quality Profile antes y después?:** Sí / No  
- **¿Se ha utilizado el mismo Quality Gate antes y después?:** Sí / No  
- **Si alguno ha cambiado, justificar el motivo y explicar cómo afecta a la comparación:**  

### Resultado sobre el problema seleccionado

- [ ] Resuelto.
- [ ] Mejorado parcialmente.
- [ ] Se mantiene, pero la decisión queda justificada.
- [ ] Ha aparecido un efecto no esperado que requiere revisión.

**Interpretación del cambio:**  

**¿La mejora de la métrica corresponde realmente a una mejora del código?:** Sí / No / Parcial  

**Justificación:**  

> La comparación debe hacerse sobre el mismo proyecto y un contexto equivalente. Si cambia la rama, el commit, el alcance analizado o cualquier condición relevante, debe explicarse.

---

## 10. Actualización de documentación y deuda técnica

### `docs/quality/quality-plan.md`

- [ ] Se ha actualizado la incidencia / deuda seleccionada.
- [ ] Se ha registrado la decisión adoptada.
- [ ] Se ha añadido la evidencia antes/después.
- [ ] Se ha registrado el Quality Profile y Quality Gate utilizados cuando sean relevantes.
- [ ] Se ha indicado el commit / fecha correspondiente.
- [ ] Se han actualizado responsables o acciones, si procede.

### Deuda pendiente

- **Qué queda pendiente después del Hito 3:**  
- **Qué se acepta conscientemente:**  
- **Motivo:**  
- **Prioridad futura:**  

---

## 11. Evidencias

| Evidencia | Captura / enlace |
|---|---|
| Línea base Sonar / evidencia inicial |  |
| Quality Profile y reglas relevantes |  |
| Quality Gate y condiciones relevantes |  |
| Problema / issue / deuda seleccionada |  |
| Diagnóstico humano previo |  |
| Prompt y análisis del agente |  |
| Comparación humano–agente |  |
| Plan final aprobado |  |
| Diff / refactorización realizada |  |
| Pruebas de regresión |  |
| `clean verify` correcto |  |
| Sonar antes/después |  |
| `docs/quality/quality-plan.md` actualizado |  |
| Pull Request / revisión |  |

---

## 12. Pull Request, integración y revisión

- **PR:**  
- **Issue / deuda vinculada:**  
- **Rama origen:**  
- **Rama destino:**  
- **Revisor/a:**  
- **Estado:** Abierta / En revisión / Aprobada / Integrada  

### Revisión de la PR

- [ ] El problema de calidad está claramente identificado.
- [ ] La intervención está justificada.
- [ ] El alcance es correcto.
- [ ] El diff es comprensible y acotado.
- [ ] Las pruebas de regresión son suficientes.
- [ ] Build y tests son correctos.
- [ ] Existe evidencia Sonar antes/después.
- [ ] El Quality Profile y Quality Gate utilizados están identificados y comprendidos.
- [ ] Cualquier cambio de Quality Profile / Quality Gate está justificado y no busca únicamente mejorar métricas.
- [ ] La documentación afectada está actualizada.
- [ ] El uso de IA está declarado.
- [ ] Las decisiones humanas relevantes son trazables.

### Observaciones del revisor

-  
-  

---

## 13. Conclusión y defensa

### Conclusión

- **Problema de calidad seleccionado:**  
- **Por qué se priorizó:**  
- **Qué diagnosticó inicialmente el equipo:**  
- **Qué aportó el agente:**  
- **En qué coincidieron o discreparon ambos análisis:**  
- **Qué decisión humana fue más importante:**  
- **Qué cambio se realizó:**  
- **Cómo se protegió frente a regresiones:**  
- **Qué cambió en Sonar / calidad:**  
- **Qué Quality Profile y Quality Gate se utilizaron y cómo influyeron en el análisis:**  
- **Qué deuda queda pendiente:**  

### Estado final

- [ ] Problema real de calidad seleccionado y justificado.
- [ ] Diagnóstico humano realizado antes de usar IA.
- [ ] Análisis agéntico documentado.
- [ ] Comparación humano–agente realizada.
- [ ] Plan aprobado explícitamente.
- [ ] Cambio / refactorización revisado.
- [ ] Pruebas de regresión ejecutadas.
- [ ] Build completo correcto.
- [ ] Sonar ejecutado antes y después.
- [ ] Quality Profile identificado y reglas relevantes comprendidas.
- [ ] Quality Gate identificado e interpretado correctamente.
- [ ] Cualquier cambio de Quality Profile / Quality Gate está justificado.
- [ ] Resultado interpretado, no solo capturado.
- [ ] `docs/quality/quality-plan.md` actualizado.
- [ ] Evidencias completadas.
- [ ] PR revisable / integrada según corresponda.

### Resumen breve para defensa

**Problema seleccionado:**  
**Evidencia inicial:**  
**Diagnóstico humano:**  
**Qué propuso el agente:**  
**Qué aceptó / modificó / rechazó el equipo:**  
**Cambio realizado:**  
**Regresión ejecutada:**  
**Resultado Sonar antes/después:**  
**Quality Profile / Quality Gate utilizados:**  
**Conclusión:**

---

### Regla final

> **La IA puede analizar y proponer una intervención de mantenimiento, e incluso implementarla tras aprobación, pero no puede decidir por sí sola qué problema merece ser corregido ni validar su propio resultado.**
>
> **El equipo debe seleccionar, diagnosticar, comparar, aprobar, verificar y justificar la intervención con evidencias de regresión y calidad antes/después.**
