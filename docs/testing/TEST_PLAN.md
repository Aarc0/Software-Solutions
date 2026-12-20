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
- **Última actualización:**  01/12/2026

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
| FP-01 | Publicar inmueble | #11 | Flujo para controlar la persistencia, validación de fotografías y comportamiento del controlador | Parcial |
| FP-02 | Reservar inmueble con pago simulado | #64 | Flujo crítico de selección de fechas, cálculo del total y persistencia de la reserva pagada | Parcial |
| FP-03 | Lista de deseos | feat/34-Lista-Deseos | Persistencia aislada por usuario, operaciones de favoritos, acceso autenticado y registro desde una propiedad | Implementada |
| FP-04 | Listar inmuebles | #48 | Consultar datos persistidos, acceder al detalle, filtrar resultados y tratar búsquedas sin resultados | Cubierto parcialmente por pruebas de integración y unitarias |

---

## 4. Catálogo de casos de prueba

> Los casos se diseñan primero en lenguaje natural. Después, cuando proceda, se automatizan con JUnit.

| ID | Funcionalidad | Criterio protegido | Tipo de caso | Entrada / situación | Resultado esperado | Prioridad |
|---|---|---|---|---|---|---|
| CP-01 | Publicar inmueble | Alta persistente | Válido | Inmueble con datos correctos y sin fotos | Se publica el inmueble sin fotos | Alta |
| CP-02 | Publicar inmueble | Alta persistente con fotos | Válido | Inmueble con datos correctos y con fotos | Se guarda el inmueble con las fotos asociadas y los archivos existen | Alta |
| CP-03 | Publicar inmueble | Error controlado | Inválido | Imagen con formato no permitido | Se lanza una IllegalArgumentException y no se guarda el inmueble ni ningún archivo | Alta |
| CP-04 | Redirección al home | Comportamiento funcional | Válido | Publicación de un inmueble mediante el controlador | El método devuelve `redirect:/` y se invoca el servicio de publicación | Alta |
| CP-05 | Mostrar formulario | Acceso al formulario | Válido | Acceso al método `formulary()` | El controlador devuelve la vista `Formulary` | Media |
| CP-06 | Gestión de errores | Tratamiento de excepciones | Inválido | Se proporciona una excepción al método `handleError()` | El controlador devuelve la vista `error` | Media |
| CP-07 | Confirmar reserva | Persistencia tras pago simulado | Válido | Inquilino, inmueble existente y fechas válidas | Se guarda una reserva activa y pagada con el precio de las noches | Alta |
| CP-08 | Validar fechas de reserva | Fechas coherentes | Inválido | La salida es igual o anterior a la entrada | Se rechaza la solicitud y no se guarda ninguna reserva | Alta |
| CP-09 | Restringir reserva a inquilinos | Perfil habilitado | Inválido | Usuario autenticado sin perfil de inquilino | Se rechaza la reserva y no se persiste | Alta |
| CP-10 | Paso de pago | Mostrar pago o recuperar el formulario | Válido / Inválido | Fechas válidas o salida no posterior a entrada | Se muestra el pago con total o el formulario con error legible | Alta |
| CP-11 | Evitar reservas solapadas | Disponibilidad del inmueble | Inválido | Existe una reserva activa que coincide con las fechas solicitadas | Se rechaza el pago y no se crea otra reserva | Alta |
| CP-12 | Autenticar usuarios de prueba | Credenciales y roles inicializados | Válido | Usuario `renter`/clave `renter` y usuario `owner`/clave `owner` | Ambos usuarios se autentican y reciben sus roles correctos | Alta |
| CP-13 | Lista de deseos | Persistencia e aislamiento por usuario | Válido | Dos usuarios guardan el mismo inmueble y uno lo quita | Solo se elimina la relación del usuario que lo quitó; el inmueble y el favorito del otro usuario siguen existiendo | Alta |
| CP-14 | Lista de deseos | Alta duplicada y validaciones | Válido / Inválido | Se agrega dos veces el mismo inmueble; usuario o inmueble inexistente; ID nulo al quitar | No se duplican favoritos; entradas inválidas se rechazan sin guardar cambios | Alta |
| CP-15 | Lista de deseos | Registro conservando el destino y la propiedad favorita | Válido | Invitado accede a favoritos o selecciona una estrella y completa el registro | Se crea la cuenta, se conserva el favorito si lo seleccionó y la sesión regresa a la lista | Alta |
| CP-16 | Lista de deseos | Acceso y protección de acciones | Inválido | Invitado solicita la lista o envía acciones sin sesión/CSRF; se proporciona un destino externo | El invitado pasa por registro; las acciones sin CSRF se rechazan y el destino externo se descarta | Alta |
| CP-17 | Lista de deseos | Vistas y navegación de favoritos | Válido | Lista vacía o con propiedades; visita de invitado a propiedades | Se muestra el estado correspondiente, controles de agregar/quitar y el enlace de registro con el inmueble seleccionado | Media |
| CP-18 | Confirmar reserva | Rechazo de fechas, política o inmueble inválidos | Inválido | Fechas nulas o pasadas, política de cancelación nula o propiedad inexistente | Se rechaza la reserva y no se persiste | Alta |
| CP-19 | Perfil | Consulta de reservas | Válido / Inválido | Usuario con perfil de inquilino, sin ese perfil o inexistente | Se devuelven las reservas del inquilino; en los demás casos se devuelve una lista vacía sin consultar reservas | Media |
| CP-20 | Autenticación | Carga de usuario y asignación de roles | Válido / Inválido | Usuario con perfiles, sin perfiles o inexistente | Se devuelven sus credenciales y roles; usuarios sin perfil o inexistentes se rechazan | Alta |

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
| Ciudad | Sin valor o en blanco (sin filtro); ciudad con coincidencias; ciudad válida sin coincidencias (resultado vacío) | No se ha definido una entrada inválida para el campo; una ciudad sin resultados no es inválida | CP-18, CP-19, CP-25 |
| Precio máximo, habitaciones mínimas y superficie mínima | Filtro omitido (sin restricción) o valor numérico que permite seleccionar inmuebles; se comprueba la igualdad con el límite | No se ha definido ni probado el tratamiento de valores negativos | CP-18, CP-20, CP-21 |
| Comodidades y normas booleanas | Filtro omitido (sin restricción) o `true` para exigir la característica | No se ha definido una partición inválida para estos booleanos | CP-18, CP-20 |
| Fechas de búsqueda | Ambas fechas omitidas; ambas presentes con `checkOut >= checkIn`, incluida la igualdad; una sola fecha se ignora | `checkOut < checkIn` no es un intervalo válido según el criterio acordado | CP-18, CP-22, CP-23 |
| Fotos al publicar | Formatos permitidos: PNG, JPEG/JPG, GIF y WEBP | Formato no permitido, como PDF | CP-02, CP-03 |

### Valores límite

| Dato / condición | Valores límite relevantes | Comportamiento esperado | Casos asociados |
|---|---|---|---|
| Precio máximo | Precio del inmueble igual al máximo: 80 € | El inmueble se incluye en los resultados | CP-21 |
| Habitaciones mínimas | Habitaciones del inmueble iguales al mínimo: 2 | El inmueble se incluye en los resultados | CP-21 |
| Superficie mínima | Superficie del inmueble igual al mínimo: 70 m² | El inmueble se incluye en los resultados | CP-21 |
| Fechas de búsqueda | `checkOut == checkIn`; `checkOut < checkIn` | Se acepta la igualdad; para una salida anterior se muestra un error y se conservan los filtros | CP-22 |
| Solapamiento de reservas | La reserva existente termina exactamente en `checkIn` | Se considera adyacente, no solapada, y el inmueble puede aparecer | CP-24 |



---

## 6. Pruebas automatizadas implementadas

> Relacionar los casos diseñados con las pruebas JUnit existentes. Una prueba puede cubrir uno o varios casos relacionados si está justificado.

| ID caso | Clase / método JUnit | Tipo | Comportamiento protegido | Estado |
|---|---|---|---|---|
| CP-01 | PropertyPublishServiceTest.java | Unitaria | Se guarda correctamente el inmueble aunque no se agreguen fotos | Implementada |
| CP-02 | PropertyPublishServiceTest.java | Unitaria | Se guarda correctamente el inmueble con sus fotos asociadas | Implementada |
| CP-03 | PropertyPublishServiceTest.java | Unitaria | No se guarda el inmueble si el formato de imagen es incorrecto | Implementada |
| CP-04 | PropertyControllerRedirectTest.java | Unitaria | El método de publicación devuelve `redirect:/` e invoca al servicio | Implementada |
| CP-05 | PropertyControllerRedirectTest.java | Unitaria | El método `formulary()` devuelve la vista `Formulary` | Implementada |
| CP-06 | PropertyControllerRedirectTest.java | Unitaria | El método `handleError()` devuelve la vista `error` | Implementada |
| CP-07 | BookingServiceTest.java | Unitaria | Se calcula el total y se persiste una reserva activa y pagada | Implementada |
| CP-08 | BookingServiceTest.java | Unitaria | Se rechaza una estancia de cero noches sin persistir | Implementada |
| CP-09 | BookingServiceTest.java | Unitaria | Se rechaza un usuario que no tiene perfil de inquilino | Implementada |
| CP-10 | BookingControllerTest.java | Unitaria | Se muestra el paso de pago o se conserva el formulario con un error de fechas | Implementada |
| CP-11 | BookingServiceTest.java | Unitaria | Se rechaza una estancia que coincide con otra reserva activa | Implementada |
| CP-12 | `RentalPlatformApplicationTests.contextLoads` | Integración / smoke | La aplicación carga el contexto de Spring sin errores | Implementada |
| CP-13 | `HomeControllerTest.getListDevuelveLaVistaList` | Web / controlador | La ruta `/List` devuelve la vista `List`, añade `properties` al modelo y llama a `PropertyService.search(criteria)` | Implementada |
| CP-14 | `PropertyControllerTest.getPropertyConIdExistenteDevuelveDetalleConElInmuebleEnElModelo` | Web / controlador | La ruta de detalle devuelve `PropertyDetail` y entrega en el modelo la propiedad encontrada por `PropertyService.findById(id)` | Implementada |
| CP-15 | `PropertyControllerTest.getPropertyConIdInexistenteRedirigeAlListado` | Web / controlador | Si `PropertyService.findById(id)` devuelve `Optional.empty()`, la ruta responde con redirección a `/List` | Implementada |
| CP-16 | `PropertyListingIntegrationTest.listadoMuestraLosAlojamientosPersistidosEnLaBaseDeDatos` | Integración / web | La búsqueda real consulta H2 y Thymeleaf renderiza los inmuebles persistidos | Implementada |
| CP-17 | `PropertyListingIntegrationTest.cadaTarjetaEnlazaConElDetalleDelAlojamientoCorrespondiente`; `detalleMuestraInformacionDelAlojamientoYBotonReservar` | Integración / web | Los enlaces de tarjetas usan el ID del inmueble y la vista de detalle muestra información y el botón «Reservar» | Implementada |
| CP-18 | `PropertyListingIntegrationTest.filtroReduceElListado`; `filtroDeFechasSoloIncluyeAlojamientosDisponiblesYNoReservados` | Integración / web | Cada filtro del formulario reduce resultados; las fechas consideran disponibilidad y reservas activas | Implementada (13 casos de filtros individuales y 1 de fechas) |
| CP-19 | `PropertyListingIntegrationTest.listadoMuestraMensajeCuandoLosFiltrosNoEncuentranAlojamientos` | Integración / web | La plantilla muestra el mensaje de lista vacía cuando no hay coincidencias | Implementada |
| CP-20 | `PropertyListingIntegrationTest.filtroCombinadoSoloIncluyeAlojamientosQueCumplenTodosLosCriterios` | Integración / web | La búsqueda combina ciudad, precio máximo, habitaciones mínimas y piscina, excluyendo al inmueble que no cumple todos los criterios | Implementada |
| CP-21 | `PropertyListingIntegrationTest.filtroAceptaValoresIgualesALosLimitesIndicados` | Integración / web | Precio, habitaciones y superficie iguales a los límites solicitados siguen cumpliendo el filtro | Implementada |
| CP-22 | `PropertyServiceTest.searchPermiteFechasDeEntradaYSalidaIguales`; `PropertyServiceTest.searchRechazaSalidaAnteriorAEntradaSinConsultarRepositorio`; `PropertyListingIntegrationTest.filtroAceptaFechasDeEntradaYSalidaIguales`; `PropertyListingIntegrationTest.filtroConSalidaAnteriorMuestraErrorYConservaLasFechas` | Unitaria / integración | Se acepta la igualdad; si la salida es anterior, se muestra un error, se conservan los filtros y no se consulta el repositorio | Implementada |
| CP-23 | `PropertyServiceTest.searchIgnoraFechasCuandoSoloExisteUna`; `PropertyServiceTest.searchIgnoraFechasCuandoSoloExisteLaSalida` | Unitaria / servicio | Cuando solo existe entrada o solo existe salida, ambas fechas se envían como `null` al repositorio | Implementada |
| CP-24 | `PropertyListingIntegrationTest.reservaAdyacenteAlIntervaloSolicitadoNoImpideLaBusqueda` | Integración / persistencia | Una reserva que termina exactamente al comenzar el intervalo no se considera solapada | Implementada |
| CP-25 | `PropertyServiceTest.searchEliminaEspaciosDeLaCiudad`; `PropertyServiceTest.searchInterpretaCiudadEnBlancoComoSinFiltro` | Unitaria / servicio | La ciudad se recorta y una ciudad formada solo por espacios se interpreta como ausencia de filtro | Implementada |
| CP-26 | `PropertyListingIntegrationTest.detalleSinFotoNiDescripcionMuestraMensajesAlternativos` | Integración / web | El detalle sin foto ni descripción muestra mensajes alternativos y mantiene el botón de reserva | Implementada |
| CP-27 | `PropertyListingIntegrationTest.detalleSinFotoNiDescripcionMuestraMensajesAlternativos` | Integración / web | El detalle contiene enlaces visibles hacia `/List` y hacia `/` | Implementada |
| CP-28 | RentalPlatformApplicationTests.java | Integración | Los dos usuarios demo se autentican con las credenciales indicadas y sus roles esperados | Implementada |
| CP-29 | WishlistWorkflowIntegrationTest.shouldPersistFavoritesSeparatelyAndKeepPropertyAfterRemovingOneFavorite | Integración | Los favoritos se persisten por usuario; quitar uno no borra el inmueble ni afecta al otro usuario | Implementada |
| CP-30 | UserWishlistServiceTest.shouldNotAddSamePersistedPropertyTwice; shouldRejectFavoriteForUnknownUserWithoutLookingUpProperty; shouldRejectFavoriteForUnknownPropertyWithoutSavingUser; shouldRejectNullPropertyIdWhenRemovingFavorite | Unitaria | Duplicados y entradas inválidas no producen cambios incorrectos | Implementada |
| CP-31 | WishlistWorkflowIntegrationTest.shouldRegisterLogInAndSaveThePropertySelectedByGuest; shouldSendGuestWishlistAccessThroughRegistrationAndReturnAfterSignup | Integración | El registro conserva el destino, la propiedad seleccionada cuando existe y crea una sesión autenticada | Implementada |
| CP-32 | WishlistWorkflowIntegrationTest.shouldRequireLoginAndCsrfForWishlistActions; shouldSendGuestWishlistAccessThroughRegistrationAndReturnAfterSignup | Integración | Las acciones sin CSRF se bloquean y los destinos externos de regreso se descartan | Implementada |
| CP-33 | WishlistWorkflowIntegrationTest.shouldShowFavoriteControlsAndRemoveFavoriteFromTheRenderedPages; shouldLinkGuestStarToRegistrationWithTheSelectedProperty | Integración | Se renderizan las vistas con y sin favoritos, controles de acción y enlace de registro | Implementada |
| CP-34 | BookingServiceTest.shouldRejectNullDatesWithoutSavingBooking; shouldRejectStayStartingInThePastWithoutSavingBooking; shouldRejectNullCancellationPolicyWithoutSavingBooking; shouldRejectUnknownPropertyWithoutSavingBooking | Unitaria | Se rechazan entradas inválidas de reserva sin persistir | Implementada |
| CP-35 | ProfileServiceTest.shouldReturnBookingsForRenter; shouldReturnNoBookingsForUserWithoutRenterProfile; shouldReturnNoBookingsForUnknownUser | Unitaria | La consulta de reservas del perfil depende de que exista un usuario con perfil de inquilino | Implementada |
| CP-36 | CustomUserDetailsServiceTest.shouldLoadUserWithBothAssignedRoles; shouldRejectUnknownUser; shouldRejectUserWithoutAssignedProfile | Unitaria | Se cargan roles de usuario y se rechazan identidades inexistentes o sin perfil | Implementada |

> CP-12 solo comprueba que carga el contexto de Spring. La autenticación de usuarios demo y sus roles no están cubiertos por esa prueba ni se consideran verificados en este plan.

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

- [x] Las pruebas están relacionadas con requisitos, criterios o comportamientos relevantes.
- [x] Existen casos válidos, inválidos y límite cuando corresponda.
- [x] Las aserciones comprueban resultados significativos.
- [x] Las pruebas pueden fallar ante defectos reales relacionados con el comportamiento protegido.
- [x] No existen pruebas vacías o que siempre pasen.
- [x] No se mezclan demasiados objetivos no relacionados en una misma prueba.
- [x] Se han detectado y corregido pruebas frágiles cuando ha sido necesario.
- [x] El equipo comprende qué protege cada prueba relevante.
- [x] Las pruebas pueden ejecutarse de forma reproducible con Maven.

### Pruebas frágiles, débiles o poco significativas detectadas

| Prueba | Problema detectado | Decisión | Estado |
|---|---|---|---|
| Esqueleto inicial de `PropertyPublishServiceTest` (CP-02) | Aserciones idénticas a CP-01: no comprobaba fotos ni archivos | Modificar | Resuelto |
| Esqueleto inicial de CP-03 | La IA forzaba las excepciones en vez de probar el comportamiento real | Modificar | Resuelto |

---

## 8. Defecto deliberado — Evidencia S6

> Durante S6 el equipo debe introducir de forma controlada al menos un defecto para comprobar si una prueba es capaz de detectarlo.

- **Prueba seleccionada:** PropertyPublishServiceTest shouldAcceptPropertyWhenProvidingPhotos (CP-02)
- **Comportamiento protegido:** Al publicar un inmueble con fotos válidas, las fotos quedan asociadas al inmueble
- **Defecto introducido:** Eliminar la parte del código que se encarga de añadir las fotos 
  - > property.getPhotos().add(new Photos("/uploads/" + fileName, property));
- **Resultado esperado:** Que el test encargado de detectar el fallo (CP-02) falle debido a que no se añadió la foto
- **¿La prueba falló?:** Sí
- **Corrección realizada:** Añadir la linea que se encarga de añadir las fotos a la propiedad   
- **Resultado después de corregir:** Los tests pasan y `BUILD SUCCESS`.

### Evidencia de ejecución

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
```

- **Resultado antes del defecto:**  
  - `Comando ejecutado: ./mvnw test verify`
  - ![alt text](image.png)
  - ![alt text](image-1.png)
- **Resultado con el defecto:**  
  - `Comando ejecutado: ./mvnw test verify`
  - ![alt text](image-2.png)
- **Resultado tras la corrección:**  
  - `Comando ejecutado: ./mvnw test verify`
  - ![alt text](image-4.png)
  - ![alt text](image-3.png)
 


> La finalidad no es romper el proyecto sin motivo, sino demostrar que la prueba puede detectar el defecto que afirma proteger.

---

## 9. Ejecución reproducible del conjunto de pruebas

### Comandos de referencia

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
```

### Estado actual

- [x] El conjunto de pruebas puede ejecutarse desde Maven.
- [x] El build completo finaliza correctamente.
- [x] Los fallos existentes están identificados y documentados.
- [x] No existen pruebas deshabilitadas o eliminadas únicamente para obtener un build verde.

### Última ejecución

- **Fecha:**  19/12/2026
- **Comando:** `./mvnw test`
- **Resultado:**  BUILD SUCCESS
- **Tests ejecutados:**  29; fallos: 0; errores: 0; omitidos: 0
- **Incidencias:** `./mvnw clean test` dentro del sandbox no pudo inicializar Mockito porque Byte Buddy no pudo adjuntar su agente JVM. La repetición de `./mvnw test` fuera del sandbox terminó correctamente. Maven también informó una declaración duplicada del plugin de SonarQube.

---

## 10. Verificación y relación con cobertura y calidad

> Esta sección se completa progresivamente durante S7 y S8.
>
> **Importante:** la cobertura y Sonar aportan evidencias complementarias, pero no sustituyen el diseño de buenos casos de prueba. El **Hito 2** se cierra en **S7** con pruebas y verificación automatizada; Sonar pertenece a la dimensión de **Calidad** y prepara información para el mantenimiento posterior.

### 10.1 Verificación — S7 · Maven y Surefire

> Registrar aquí la evidencia mínima de que el conjunto de pruebas puede ejecutarse de forma reproducible fuera del IDE.

- **Fecha de verificación:** 01/12/2026
- **Rama / commit verificado:** test/55-automatic-verification
- **Comandos ejecutados:** `./mvnw clean test` y `./mvnw clean verify`

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean verify
```

- **Resultado de `test`:**  ![alt text](image-6.png)
- **Resultado de `verify`:**  ![alt text](image-8.png)
- **Número de tests ejecutados:**  7
- **Fallos o errores relevantes:**  0
- **Informe Surefire revisado:** `target/surefire-reports/`  
- **Evidencia / enlace:** Capturas `image-6.png` (test) e `image-8.png` (verify), con el comando y `BUILD SUCCESS`. Commit verificado: [enlace al commit en GitHub](https://github.com/Aarc0/Software-Solutions/commit/e2cec5639f362469461b8d485343f06b09a69509)

### 10.2 Cobertura — S7 · JaCoCo

- **Informe generado:** `target/site/jacoco/index.html`
- **Cobertura observada de forma global:**
  - ![alt text](image-10.png)

- **Clase / paquete / comportamiento revisado:**
  - Se ha revisado el paquete `es.uclm.rental_platform.domain`, especialmente la clase `Property`, que presenta instrucciones sin cubrir.
  - También se ha revisado la clase `PropertyController`, donde inicialmente no existían pruebas para comprobar el comportamiento de sus métodos principales.

- **Zonas importantes con cobertura insuficiente:**
  - Los métodos de `PropertyController` (`formulary`, `publishProperty`, `handleError`) no se ejecutaban en ninguna prueba.


- **Ramas o casos relevantes no ejercitados:**
  - Las rutas de excepción de `PropertyService` (`IOException`, `RuntimeException` y borrado de archivos), si siguen en rojo en el informe nuevo.


- **Justificación de zonas no cubiertas cuando proceda:**
  - En la clase `Property` del paquete `domain`, se mantiene parte de la cobertura sin alcanzar porque las instrucciones no cubiertas corresponden principalmente a getters y setters que no aportan un comportamiento de negocio relevante que necesitemos verificar individualmente.
  - provocar las excepciones de `PropertyService` obligaría a forzarlas artificialmente, lo que no comprueba el comportamiento real; se deja como pendiente.

> No se exige perseguir un porcentaje concreto por sí mismo. La cobertura debe interpretarse en relación con comportamientos, requisitos, casos de prueba y riesgos reales.

### 10.3 Interpretación y decisión — S7

> La cobertura debe provocar una decisión técnica explícita, aunque la decisión sea no añadir ninguna prueba.

- **Carencia o riesgo detectado:** No existían pruebas unitarias que comprobaran el comportamiento del controlador al publicar un inmueble y devolver la redirección al usuario.
- **Caso(s) del plan afectados:** CP-04, CP-05 y CP-06.
- **Decisión:** Añadir pruebas unitarias.
- **Cambio realizado:** Se ha creado la clase `PropertyControllerRedirectTest.java`, utilizando JUnit y Mockito. Se han añadido pruebas para comprobar que:
  - El método `publishProperty()` devuelve `redirect:/` y ejecuta el servicio de publicación.
  - El método `formulary()` devuelve la vista `Formulary`.
  - El método `handleError()` devuelve la vista `error`.
- **Motivo:** Estos comportamientos forman parte de la responsabilidad del controlador y conviene comprobar que se mantienen correctamente ante futuros cambios.
- **Resultado tras repetir `test` / `verify`:** 
  - ![alt text](image-12.png)
  - ![alt text](image-13.png)
- **Relación con AI-02, si procede:** Secciones 4 y 6 de AI-02: la propuesta de la IA de cubrir las zonas de excepciones forzando errores se rechazó y se sustituyó por pruebas del controlador.
- **Evidencia / enlace:**
  - ![alt text](image-9.png)
  - ![alt text](image-11.png)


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
| Probar flujo HTTP completo | Es necesario comprobar que se puede navegar correctamente por la interfaz | Media | [responsable] | Pendiente |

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
  - Publicación de inmuebles, persistencia sin fotografías, asociación de fotografías, validación de formatos y comportamiento del controlador.
- **Pruebas automatizadas relevantes:** 
  - `PropertyPublishServiceTest` y `PropertyControllerRedirectTest`, implementadas con JUnit y Mockito.
- **Carencias actuales:** 
  - No se ha comprobado el flujo HTTP completo mediante pruebas de integración o de controlador.
- **Próxima prioridad de pruebas:** 
  - Verificar los escenarios de error y ampliar la cobertura de los comportamientos relevantes.
- **Estado general:** 
  - En progreso.
