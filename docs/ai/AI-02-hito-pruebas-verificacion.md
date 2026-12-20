# AI-02 — Hito 2 · Pruebas y verificación con IA agéntica

> **Ingeniería del Software II · Laboratorio 2026-2027**
>
> Esta ficha documenta el **Hito 2 de IA agéntica**, centrado exclusivamente en la revisión, mejora y verificación de una prueba automatizada propuesta por IA.
>
> Se completa progresivamente durante **S6 y S7**. La sesión **S8 (Sonar y gestión de la calidad)** pertenece a la dimensión de Calidad y prepara evidencias que podrán alimentar posteriormente el **Hito 3 · Mantenimiento de la calidad**, pero **no forma parte del Hito 2**.

---

## 1. Identificación

- **Equipo / empresa:**  Software & Solutions
- **Integrantes:**  
  - Andrés Alejandro Rojas Cardona
  - Mario Sierra Iniesta
  - Aitor Vadillo Sanchez
  - Miguel Romo Serrano
  - Pablo Calderón Bermejo
- **Repositorio:**  
  - > https://github.com/Aarc0/Software-Solutions
- **Issue / requisito relacionado:**  
  - #11 Publicar inmueble
  - #50 Subissue relacionada con las pruebas
  - #55 Issue relacionada con la verificación automatizada con maven y JaCoCo
- **Criterio o comportamiento protegido:**
  - Al publicar un inmueble con fotos en formatos permitidos, las fotos quedan asociadas al inmueble y los archivos se guardan.
- **Responsable principal del Hito 2:**  
  - Pablo Calderón Bermejo
- **Participantes y contribución de cada uno:**  
  - Entre todos hemos realizado los distintos tests de las clases que hemos desarrollado o ayudado a desarrollar
  - Andrés Alejandro Rojas Cardona 20%
  - Mario Sierra Iniesta 20%
  - Aitor Vadillo Sanchez 20%
  - Miguel Romo Serrano 20%
  - Pablo Calderón Bermejo 20%

---

## 2. Diseño humano previo

> Completar antes de pedir al agente una propuesta de prueba.

- **Caso relacionado de `docs/testing/TEST_PLAN.md`, si procede:** 
  - CP-02 
- **Entrada / situación:**
  - Inmueble con datos correctos y cuatro fotos con formatos permitidos (`image/png`, `image/jpg`, `image/gif`, `image/webp`)
- **Resultado esperado:**
  - Se guarda el inmueble con las cuatro fotos asociadas y los cuatro archivos existen en la carpeta de subida.
- **Tipo de caso:** Válido / Inválido / Límite / Regresión  
  - Válido
- **Qué defecto debería detectar una buena prueba:**  
  - Que el servicio guarde el inmueble pero no asocie la foto ni escriba el archivo.
- **Qué aserción o resultado observable debería comprobar:**
  - Que el inmueble tiene tantas fotos asociadas como se enviaron y que la carpeta de subida contiene el mismo número de archivos

### Contexto proporcionado al agente

- [x] Repoitorio abierto.
- [x] `AGENTS.md` y skill de revisión de pruebas aplicable.
- [x] Issue / criterio de aceptación.
- [x] `docs/testing/TEST_PLAN.md`.
- [x] Código de producción relevante.
- [x] Pruebas existentes relacionadas.

**Herramienta / agente:**  
Codex

**Prompt principal:**

```text
Se le solicitó a la IA realizar un esqueleto para las pruebas de publicar un inmueble y poder realizar dobles, se le indicó que tenía que leer el archivo AGENTS.md y que no puede realizar ningún cambio en el código por si mismo.
```

---

## 3. Propuesta inicial de la IA

### Prueba propuesta

- **Clase / método:**  `PropertyPublishServiceTest.java`
- **Datos de prueba:** Inmueble de prueba sin guardarlo en la base de datos y cuatro fotos creadas con `MockMultipartFile` (png, jpg, gif y webp).
- **Aserciones:** Se devuelve el inmueble, tiene tantas fotos asociadas como se enviaron, hay el mismo número de archivos en la carpeta temporal y se verifica que se llamó una vez a `save`.  
- **Qué pretende comprobar:**  Que al publicar con una foto válida se asocia al inmueble y se escribe en el archivo
- **Tipo de prueba:** Unitaria  

### Valoración inicial del equipo

- **¿Protege realmente el criterio seleccionado?:** Sí
- **¿Los datos de entrada son adecuados?:** Sí
- **¿Las aserciones son significativas?:** Parcial
- **¿Incluye los casos límite relevantes?:** No aplica  
- **¿Podría pasar aunque exista un defecto importante?:** Sí. En el esqueleto inicial las aserciones de CP-02 eran idénticas a las de CP-01, por lo que pasaba aunque se ignoraran las fotos, y en CP-03 la IA forzaba las excepciones.

---

## 4. Revisión humana y mejora

### Carencia detectada

- **CP-02:** en el esqueleto inicial, las aserciones del caso "con fotos" eran idénticas a las del caso "sin fotos". No comprobaba las fotos asociadas ni los archivos, y habría pasado aunque el servicio ignorase las fotos.
- **CP-03:** aunque se pidió que las pruebas no pasaran siempre, la IA lanzaba ella misma las excepciones (`IOException`, `RuntimeException`) en vez de dejar que las lanzara `PropertyService`.


### Cambio realizado

- **CP-02:** se añadieron las aserciones del número de fotos asociadas y de archivos escritos, y se probaron cuatro formatos permitidos.
- **CP-03:** se sustituyó la excepción forzada por una entrada real con formato no permitido (PDF).

### Motivo del cambio

- Una prueba que solo aumenta el "verde" de cobertura no protege nada, debe poder fallar cuando el comportamiento se rompe.

### Defecto que ahora puede detectar

- CP-02: que el servicio no asocie las fotos o no escriba los archivos (comprobado con el defecto deliberado).
- CP-03: que el servicio deje de rechazar formatos no permitidos.

### Decisión sobre la propuesta

- [ ] Aceptada sin cambios.
- [x] Modificada.
- [ ] Rechazada y sustituida por otra propuesta.

**Justificación:**

- El esqueleto tenía una base válida, esqueleto de la clase, dobles de los repositorios, `MockMultipartFile` y carpeta temporal, por lo que no hizo falta rechazarla.
- El fallo estaba en cómo provocaba el caso inválido. Forzaba ella misma las excepciones `IOException`, `RuntimeException` en lugar de dejar que las lanzara el código de producción. La prueba pasaba sin comprobar el comportamiento real y aumentaba el "verde" de cobertura sin proteger nada.
- Se modificó ese punto y debido a que usó una librería llamada `Mockito` para realizar las pruebas investigamos qué era lo que hacía y consistía en crear dobles de las clases tal y como se nos pedía en las prácticas, por lo que hemos decidido seguir usandola para futuras pruebas.

---

## 5. Verificación de la prueba

### Ejecución reproducible

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
```

- **Resultado:**  
- ![alt text](image-12.png)

### Defecto deliberado

- **Defecto introducido:**  `En PropertyService.crear(property,fotos)`, hemos comentado la parte relativa a añadir las fotos.
- **Resultado esperado con el defecto:**  Fallo debido a que la foto no se asocia
- **¿La prueba falló?:** Sí
- **Qué demuestra ese fallo:**  Que la aserción del número de fotos detecta que la foto no se asocia
- **Corrección realizada:** Descomentar la linea
- **Resultado tras corregir:**  Los test pasan.

### Evidencia mínima obligatoria

- **Prueba propuesta por IA:** PropertyPublishServiceTest.java
- **Carencia detectada:** CP-02: aserciones idénticas a las de CP-01. CP-03: excepciones forzadas por la IA.
- **Cambio realizado:** Aserciones de fotos y archivos en CP-02; formato no permitido real en CP-03.
- **Motivo:**  Que el test pueda fallar si se ignoran las fotos.
- **Defecto que ahora puede detectar:** Fotos sin asociar o archivos sin escribir (CP-02); formatos no permitidos aceptados (CP-03).
- **Resultado de ejecución:**  TEST_PLAN.md, sección 8.

---

## 6. Verificación automatizada y cobertura · S7

> En S7 se completa la parte de verificación del Hito 2 y se actualiza también `docs/testing/TEST_PLAN.md` con la ejecución reproducible, la cobertura observada y la decisión tomada a partir de esa evidencia.

- [x] Las pruebas se ejecutan correctamente mediante Maven / Surefire.
- [x] El build completo es reproducible.
- [x] Se ha generado el informe de cobertura con JaCoCo.
- [x] La cobertura se ha interpretado en relación con requisitos, casos de prueba y defectos.
- [x] Se han identificado zonas relevantes poco ejercitadas cuando proceda.
- [x] Se ha decidido si hace falta añadir, mejorar o mantener una prueba sin cambios.
- [x] La decisión adoptada se ha reflejado en `docs/testing/TEST_PLAN.md`.
- [x] La prueba trabajada en el Hito 2 sigue siendo válida dentro del conjunto completo.

### Evidencia de verificación S7

- **Resultado Maven / Surefire:** `TEST_PLAN.md` 10.1 
- **Zona de cobertura revisada:**  PropertyController y Property
- **Carencia o riesgo detectado, si existe:**  El controller no tenía pruebas.
- **Decisión tomada:** Añadir prueba  
- **Actualización realizada en `docs/testing/TEST_PLAN.md`:** CP-04 a CP-06 y secciones 6, 10.2, 10.3 y 11.
- **Evidencia enlazada:**  TEST_PLAN.md 10.2 y 10.3

### Decisiones tomadas a partir de la ejecución y cobertura


- Se añadieron pruebas unitarias del controlador.
- La IA propuso cubrir las zonas de excepciones forzando errores; se rechazó y se implementaron las pruebas del controlador.
- Se justificó no cubrir getters y setters.

> **Cobertura alta no implica automáticamente buenas pruebas.** La evidencia debe demostrar capacidad real para detectar defectos relevantes.

---

## 7. Evidencias

| Evidencia | Captura / enlace |
|---|---|
| Propuesta inicial de prueba por IA | Implementar tests para dejar en verde las zonas de las excepciones |
| Revisión / carencia detectada | Sección 4 de AI-02 |
| Mejora realizada por el equipo | [enlace al commit en GitHub](https://github.com/Aarc0/Software-Solutions/commit/e2cec5639f362469461b8d485343f06b09a69509) |
| Defecto deliberado y ejecución | TEST_PLAN.md sección 8 |
| Resultado Maven / Surefire | TEST_PLAN.md sección 10.1 |
| Cobertura JaCoCo interpretada | TEST_PLAN.md, secciones 10.2 y 10.3 |

---

## 8. Conclusión y defensa

### Conclusión

- **Qué aportó la IA:**  Aportó la estructura de las pruebas y una nueva librería bastante útil a la hora de realizar pruebas.
- **Qué tuvo que revisar o corregir el equipo:** Las aserciones, los fallos provocados que solamente hacían que salise más "verde" 
- **Qué decisión humana fue más importante:**  Hacer manualmente las aserciones, demostrar el defecto deliberado, detectar fallo en el criterio de la IA.
- **Qué defecto puede detectar ahora la prueba:**  Que el servicio no asocie la foto al inmueble.
- **Cómo se verificó:**  Comentando la linea y verificando que el test no pasaba.

### Estado final

- [x] Prueba IA revisada críticamente.
- [x] Carencia identificada.
- [x] Mejora aplicada o rechazo justificado.
- [x] Defecto deliberado detectado.
- [x] Build y pruebas correctos.
- [x] Ejecución reproducible con Maven / Surefire.
- [x] Cobertura JaCoCo interpretada.
- [x] Evidencias completadas.

### Resumen breve para defensa

**Prueba seleccionada:** CP-02 (con una carencia adicional detectada en CP-03)
**Carencia detectada:** Aserciones de CP-02 idénticas a las de CP-01 y excepciones forzadas en CP-03
**Cambio realizado:** Aserciones de fotos y archivos; formato no permitido real
**Defecto que ahora detecta:** Foto no asociada con inmueble
**Resultado de ejecución:** Con el defecto, CP-02 falla; al corregirlo, `BUILD SUCCESS`
**Decisión tomada a partir de la cobertura:** Añadir pruebas al controller para detectar redirección. 
**Conclusión:**  La IA propuso test buenos como comprobar que se añadieran propiedades con y sin fotos pero hubo que revisarlo ya que hacía cosas que no servían para comprobar si el comportamiento funcionaba o no.

---

### Regla final

> **La IA puede proponer una prueba, pero el equipo debe revisar si protege realmente el comportamiento esperado, mejorarla cuando sea necesario y demostrar mediante ejecución reproducible que detecta el defecto que afirma proteger.**
>
> La evidencia de **Sonar y calidad** se trabaja fuera de este hito y se incorpora al **Hito 3 · Mantenimiento de la calidad** cuando corresponda.