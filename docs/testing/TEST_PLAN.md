# TEST_PLAN — Plan de Pruebas del Proyecto

> **Ingeniería del Software II · Laboratorio 2026-2027**  
> Este documento recoge la estrategia global de pruebas del proyecto y se actualiza progresivamente durante las sesiones S6–S8 y el resto del desarrollo.
>
> **Es un único documento para todo el proyecto.** No debe duplicarse por cada issue, historia de usuario o prueba. Los casos y pruebas relevantes se registran de forma resumida en las tablas y solo se documentan con mayor detalle cuando exista una decisión, carencia, defecto o evidencia especialmente significativa.
>
> El objetivo no es maximizar el número de tests ni alcanzar un porcentaje aislado de cobertura, sino comprobar comportamientos relevantes mediante pruebas comprensibles, reproducibles y capaces de detectar defectos.

---

## 1. Identificación

- **Equipo / empresa:** Software & Solutions 
- **Repositorio:** https://github.com/Aarc0/Software-Solutions
- **Versión del documento:** 0.1  
- **Responsable de mantener el plan:** Andrés Alejandro Rojas Cardona
- **Sprint / iteración actual:**  3
- **Última actualización:**  13/11/2026

---

## 2. Estrategia general de pruebas

### Objetivo

>Con las pruebas automatizadas queremos detectar de forma repetible
>los defectos que afecten a los criterios de aceptación de las funcionalidades
>más relevantes del proyecto, y poder comprobar que siguen funcionando
>cuando el código cambia.


### Prioridades actuales

- Flujos funcionales críticos.
- Reglas de negocio relevantes.
- Validaciones y errores controlados.
- Persistencia y consultas significativas.
- Comportamientos propensos a fallo.
- Funcionalidades modificadas o susceptibles de regresión.

### Tipos de prueba utilizados

| Tipo | Cuándo se utiliza | Ejemplos en el proyecto |
|---|---|---|
| Unitaria | Para comprobar una clase, método o regla de negocio de forma aislada |  |
| Integración | Para comprobar la colaboración entre varios componentes o con persistencia |  |
| Web / controlador | Para comprobar rutas, formularios o respuestas cuando aporte valor |  |

> El equipo no tiene que utilizar todos los tipos de prueba en todas las funcionalidades. Debe seleccionar el nivel de prueba adecuado al comportamiento que quiere proteger.

---

## 3. Funcionalidades y comportamientos prioritarios

> Registrar aquí los principales flujos o comportamientos que el equipo considera relevantes para probar. No es necesario incluir todas las issues del proyecto.

| ID | Funcionalidad / comportamiento | Issue o requisito relacionado | Motivo de prioridad | Estado de pruebas |
|---|---|---|---|---|
| FP-01 | Publicar inmueble | #11 | Flujo para controlar la persistencia y errores controlados | Pendiente |
| FP-02 | Listar inmuebles | #48 | Consultar datos persistidos, acceder al detalle, filtrar resultados y tratar búsquedas sin resultados | Cubierto parcialmente por pruebas de integración y unitarias |
| FP-03 |  |  |  | Pendiente / Parcial / Cubierto |

---

## 4. Catálogo de casos de prueba

> Los casos se diseñan primero en lenguaje natural. Después, cuando proceda, se automatizan con JUnit.

| ID    | Funcionalidad     | Criterio protegido         | Tipo de caso | Entrada / situación                     | Resultado esperado | Prioridad |
|---|---|---|---|---|---|---|
| CP-01 | Publicar inmueble | Alta persistente           | Válido       | Inmueble con datos correctos y sin foto | Se publica el inmueble sin fotos | Alta |
| CP-02 | Publicar inmueble | Alta persistente con fotos | Válido       | Inmueble con datos correctos y con foto | Se guarda con una foto asociada y el archivo existe | Alta |
| CP-03 | Publicar inmueble | Error controlado           | Inválido     | Imagen con formato no permitido | Lanzar un IllegalArgumentException, no se guarda el inmueble ni ningún archivo | Alta |

| CP-04 | Listar inmuebles | Consulta de los alojamientos | Válido | El servicio devuelve una lista vacía simulada | La ruta `/List` muestra la vista `List`, añade la lista al modelo y consulta al servicio con los criterios recibidos | Media |
| CP-05 | Mostrar detalle de inmueble | Consulta de un alojamiento existente | Válido | Solicitud `GET /property/{id}` con un ID encontrado por el servicio | Se devuelve la vista `PropertyDetail` y el alojamiento queda disponible en el modelo | Media |
| CP-06 | Mostrar detalle de inmueble | Tratamiento de un ID inexistente | Inválido | Solicitud `GET /property/{id}` con un ID que el servicio no encuentra | El controlador responde con una redirección a `/List` | Media |
| CP-07 | Listar inmuebles | Reflejar los alojamientos persistidos | Válido | Hay inmuebles guardados en H2 y se solicita `/List` sin filtros | La vista renderizada muestra los inmuebles recuperados de la base de datos | Alta |
| CP-08 | Navegar desde el listado al detalle | Abrir el detalle y mostrar opción de reserva | Válido | Se solicita `/List` con inmuebles persistidos y después `/property/{id}` | Cada tarjeta enlaza al ID correcto; el detalle muestra información del inmueble y el botón «Reservar» | Alta |
| CP-09 | Filtrar listado de inmuebles | Reducir resultados según los filtros | Válido | Búsqueda con cada criterio del formulario y con fechas disponibles/reservadas | Solo se muestran inmuebles que cumplen los criterios | Alta |
| CP-10 | Filtrar listado de inmuebles | Informar cuando no hay coincidencias | Válido sin resultados | Se solicita `/List` con un filtro que no coincide con ningún inmueble | La vista muestra el mensaje de que no hay alojamientos que coincidan | Alta |
| CP-11 | Filtrar listado de inmuebles | Combinación simultánea de varios filtros | Válido | Se solicita `/List` con ciudad, precio, habitaciones y/o comodidades que deben cumplirse a la vez | Solo se muestran inmuebles que cumplen todos los filtros indicados | Alta |
| CP-12 | Filtrar listado de inmuebles | Valores límite de precio, habitaciones y superficie | Límite | El valor del inmueble coincide exactamente con el máximo o mínimo solicitado | El inmueble se incluye porque cumple el límite | Alta |
| CP-13 | Filtrar listado de inmuebles por fechas | Fecha de salida igual o anterior a la entrada | Inválido | Las fechas contienen el mismo día o la salida anterior a la entrada | Las fechas no realizan una búsqueda inválida y se trata el criterio de forma controlada | Alta |
| CP-14 | Filtrar listado de inmuebles por fechas | Tratamiento de una sola fecha | Inválido | Solo se indica una fecha de entrada o una fecha de salida | No se aplica el filtro temporal incompleto | Alta |
| CP-15 | Filtrar listado de inmuebles por fechas | Reserva adyacente al intervalo solicitado | Límite | Una reserva termina el día de entrada o comienza el día de salida | El límite adyacente no se considera solapamiento activo | Alta |
| CP-16 | Filtrar listado de inmuebles | Normalización de la ciudad | Válido | Se solicita una ciudad con mayúsculas o espacios iniciales/finales | La búsqueda compara la ciudad normalizada y una ciudad formada solo por espacios se interpreta sin filtro | Media |
| CP-17 | Mostrar detalle de inmueble | Información opcional del inmueble | Válido | Se solicita el detalle de un inmueble sin foto o sin descripción | La vista se renderiza sin error y muestra el contenido disponible | Media |
| CP-18 | Navegar desde el detalle | Volver al listado o al home | Válido | Se abre el detalle desde `/List` y se utilizan los enlaces de navegación | Desde el detalle se puede volver a `/List` o a `/` | Media |

### Convención

- **Válido:** comprueba comportamiento esperado con datos correctos.
- **Inválido:** comprueba que una entrada o situación incorrecta se trata de forma controlada.
- **Límite:** comprueba valores frontera o casos especialmente sensibles.
- **Regresión:** protege un comportamiento ante cambios futuros.

---

## 5. Particiones de equivalencia y valores límite

> Utilizar esta sección únicamente en los comportamientos donde estas técnicas aporten valor. No es necesario rellenarla para cada prueba.

### Particiones de equivalencia

| Dato / condición | Partición válida | Partición inválida | Casos asociados |
|---|---|---|---|
|  |  |  |  |
|  |  |  |  |

### Valores límite

| Dato / condición | Valores límite relevantes | Comportamiento esperado | Casos asociados |
|---|---|---|---|
|  |  |  |  |
|  |  |  |  |

---

## 6. Pruebas automatizadas implementadas

> Relacionar los casos diseñados con las pruebas JUnit existentes. Una prueba puede cubrir uno o varios casos relacionados si está justificado.

| ID caso | Clase / método JUnit | Tipo | Comportamiento protegido | Estado |
|---|---|---|---|---|
| CP-04 | `HomeControllerTest.getListDevuelveLaVistaList` | Web / controlador | La ruta `/List` devuelve la vista `List`, añade `properties` al modelo y llama a `PropertyService.search(criteria)` | Implementada |
| CP-05 | `PropertyControllerTest.getPropertyConIdExistenteDevuelveDetalleConElInmuebleEnElModelo` | Web / controlador | La ruta de detalle devuelve `PropertyDetail` y entrega en el modelo la propiedad encontrada por `PropertyService.findById(id)` | Implementada |
| CP-06 | `PropertyControllerTest.getPropertyConIdInexistenteRedirigeAlListado` | Web / controlador | Si `PropertyService.findById(id)` devuelve `Optional.empty()`, la ruta responde con redirección a `/List` | Implementada |
| CP-07 | `PropertyListingIntegrationTest.listadoMuestraLosAlojamientosPersistidosEnLaBaseDeDatos` | Integración / web | La búsqueda real consulta H2 y Thymeleaf renderiza los inmuebles persistidos | Implementada |
| CP-08 | `PropertyListingIntegrationTest.cadaTarjetaEnlazaConElDetalleDelAlojamientoCorrespondiente`; `detalleMuestraInformacionDelAlojamientoYBotonReservar` | Integración / web | Los enlaces de tarjetas usan el ID del inmueble y la vista de detalle muestra información y el botón «Reservar» | Implementada |
| CP-09 | `PropertyListingIntegrationTest.filtroReduceElListado`; `filtroDeFechasSoloIncluyeAlojamientosDisponiblesYNoReservados` | Integración / web | Cada filtro del formulario reduce resultados; las fechas consideran disponibilidad y reservas activas | Implementada (13 casos de filtros individuales y 1 de fechas) |
| CP-10 | `PropertyListingIntegrationTest.listadoMuestraMensajeCuandoLosFiltrosNoEncuentranAlojamientos` | Integración / web | La plantilla muestra el mensaje de lista vacía cuando no hay coincidencias | Implementada |
| CP-11 | `PropertyListingIntegrationTest.filtroCombinadoSoloIncluyeAlojamientosQueCumplenTodosLosCriterios` | Integración / web | La búsqueda combina ciudad, precio máximo, habitaciones mínimas y piscina, excluyendo al inmueble que no cumple todos los criterios | Implementada |
| CP-12 | `PropertyListingIntegrationTest.filtroAceptaValoresIgualesALosLimitesIndicados` | Integración / web | Precio, habitaciones y superficie iguales a los límites solicitados siguen cumpliendo el filtro | Implementada |
| CP-13 | Sin prueba JUnit asociada | Unidad / integración | Proteger la entrada igual o anterior a la salida; comprobar si se ignora o rechaza según el criterio acordado | Por implementar |
| CP-14 | `PropertyServiceTest.searchIgnoraFechasCuandoSoloExisteUna`; `PropertyServiceTest.searchIgnoraFechasCuandoSoloExisteLaSalida` | Unitaria / servicio | Cuando solo existe entrada o solo existe salida, ambas fechas se envían como `null` al repositorio | Implementada |
| CP-15 | `PropertyListingIntegrationTest.reservaAdyacenteAlIntervaloSolicitadoNoImpideLaBusqueda` | Integración / persistencia | Una reserva que termina exactamente al comenzar el intervalo no se considera solapada | Implementada |
| CP-16 | `PropertyServiceTest.searchEliminaEspaciosDeLaCiudad`; `PropertyServiceTest.searchInterpretaCiudadEnBlancoComoSinFiltro` | Unitaria / servicio | La ciudad se recorta y una ciudad formada solo por espacios se interpreta como ausencia de filtro | Implementada |
| CP-17 | `PropertyListingIntegrationTest.detalleSinFotoNiDescripcionMuestraMensajesAlternativos` | Integración / web | El detalle sin foto ni descripción muestra mensajes alternativos y mantiene el botón de reserva | Implementada |
| CP-18 | `PropertyListingIntegrationTest.detalleSinFotoNiDescripcionMuestraMensajesAlternativos` | Integración / web | El detalle contiene enlaces visibles hacia `/List` y hacia `/` | Implementada |

### Criterios de diseño

Las pruebas implementadas deberían, cuando resulte aplicable:

- seguir una estructura comprensible **Arrange – Act – Assert**;
- tener nombres descriptivos;
- utilizar datos de prueba claros;
- contener aserciones significativas;
- comprobar un objetivo entendible;
- fallar cuando se rompe el comportamiento protegido;
- evitar dependencias innecesarias de detalles internos;
- ser repetibles desde Maven.

---

## 7. Revisión de calidad de las pruebas

> Esta sección sirve para revisar el conjunto de pruebas, no para crear una ficha por cada test.

### Checklist general

- [ ] Las pruebas están relacionadas con requisitos, criterios o comportamientos relevantes.
- [ ] Existen casos válidos, inválidos y límite cuando corresponda.
- [ ] Las aserciones comprueban resultados significativos.
- [ ] Las pruebas pueden fallar ante defectos reales relacionados con el comportamiento protegido.
- [ ] No existen pruebas vacías o que siempre pasen.
- [ ] No se mezclan demasiados objetivos no relacionados en una misma prueba.
- [ ] Se han detectado y corregido pruebas frágiles cuando ha sido necesario.
- [ ] El equipo comprende qué protege cada prueba relevante.
- [ ] Las pruebas pueden ejecutarse de forma reproducible con Maven.

### Pruebas frágiles, débiles o poco significativas detectadas

| Prueba | Problema detectado | Decisión | Estado |
|---|---|---|---|
|  |  | Modificar / Dividir / Eliminar / Mantener justificada | Pendiente / Resuelto |
|  |  |  |  |

---

## 8. Defecto deliberado — Evidencia S6

> Durante S6 el equipo debe introducir de forma controlada al menos un defecto para comprobar si una prueba es capaz de detectarlo.

- **Prueba seleccionada:**  
- **Comportamiento protegido:**  
- **Defecto introducido:**  
- **Resultado esperado:**  
- **¿La prueba falló?:** Sí / No  
- **Corrección realizada:**  
- **Resultado después de corregir:**  

### Evidencia de ejecución

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
```

- **Resultado antes del defecto:**  
- **Resultado con el defecto:**  
- **Resultado tras la corrección:**  

> La finalidad no es romper el proyecto sin motivo, sino demostrar que la prueba puede detectar el defecto que afirma proteger.

---

## 9. Ejecución reproducible del conjunto de pruebas

### Comandos de referencia

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
```

### Estado actual

- [ ] El conjunto de pruebas puede ejecutarse desde Maven.
- [ ] El build completo finaliza correctamente.
- [ ] Los fallos existentes están identificados y documentados.
- [ ] No existen pruebas deshabilitadas o eliminadas únicamente para obtener un build verde.

### Última ejecución

- **Fecha:**  
- **Resultado:**  
- **Incidencias:**  

---

## 10. Verificación y relación con cobertura y calidad

> Esta sección se completa progresivamente durante S7 y S8.
>
> **Importante:** la cobertura y Sonar aportan evidencias complementarias, pero no sustituyen el diseño de buenos casos de prueba. El **Hito 2** se cierra en **S7** con pruebas y verificación automatizada; Sonar pertenece a la dimensión de **Calidad** y prepara información para el mantenimiento posterior.

### 10.1 Verificación — S7 · Maven y Surefire

> Registrar aquí la evidencia mínima de que el conjunto de pruebas puede ejecutarse de forma reproducible fuera del IDE.

- **Fecha de verificación:*19 de diciembre de 2026*  
- **Rama / commit verificado:*48*  
- **Comandos ejecutados:**

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
```

- **Resultado de `test`:**  
- **Resultado de `verify`:**  
- **Número de tests ejecutados:**  
- **Fallos o errores relevantes:**  
- **Informe Surefire revisado:** `target/surefire-reports/`  
- **Evidencia / enlace:**  

### 10.2 Cobertura — S7 · JaCoCo

- **Informe generado:** `target/site/jacoco/index.html`  
- **Cobertura observada de forma global:**  
- **Clase / paquete / comportamiento revisado:**  
- **Zonas importantes con cobertura insuficiente:**
  - 
  - 

- **Ramas o casos relevantes no ejercitados:**
  - 
  - 

- **Justificación de zonas no cubiertas cuando proceda:**
  - 
  - 

> No se exige perseguir un porcentaje concreto por sí mismo. La cobertura debe interpretarse en relación con comportamientos, requisitos, casos de prueba y riesgos reales.

### 10.3 Interpretación y decisión — S7

> La cobertura debe provocar una decisión técnica explícita, aunque la decisión sea no añadir ninguna prueba.

- **Carencia o riesgo detectado:**  
- **Caso(s) del plan afectados:**  
- **Decisión:** Añadir prueba / Mejorar prueba / Mantener sin cambios / Justificar no cobertura  
- **Cambio realizado:**  
- **Motivo:**  
- **Resultado tras repetir `test` / `verify`:**  
- **Relación con AI-02, si procede:**  
- **Evidencia / enlace:**  

### 10.4 Sonar — S8 · Contexto para nuevas necesidades de prueba

- Problemas o incidencias que sugieren añadir o revisar pruebas:
  - 
  - 

- Pruebas añadidas o modificadas como consecuencia del análisis de calidad:
  - 
  - 

> **La cobertura no se interpreta como un objetivo aislado.** Debe relacionarse con requisitos, casos de prueba, defectos que se pretende detectar y zonas relevantes del código.

---

## 11. Pendientes y evolución del plan

| Pendiente / mejora | Motivo | Prioridad | Responsable | Estado |
|---|---|---|---|---|
|  |  |  |  | Pendiente |
|  |  |  |  | Pendiente |

El plan debe actualizarse cuando:

- se incorporen nuevas funcionalidades relevantes;
- cambien criterios o reglas de negocio;
- se detecten defectos significativos;
- se añadan o eliminen pruebas importantes;
- se detecten pruebas frágiles;
- JaCoCo muestre zonas relevantes no ejercitadas;
- la verificación S7 produzca una decisión sobre añadir, mejorar o justificar pruebas;
- Sonar revele nuevas necesidades de verificación;
- cambie la estrategia de pruebas del equipo.

---

## 12. Resumen del estado de pruebas

> Completar en 3–5 líneas y mantenerlo actualizado.

- **Principales comportamientos protegidos:**  
- **Pruebas automatizadas relevantes:**  
- **Carencias actuales:**  
- **Próxima prioridad de pruebas:**  
- **Estado general:** Pendiente / En progreso / Suficiente para la iteración
