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
- **Última actualización:**  20/12/2026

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
| FP-03 | Modo de reserva por inmueble | #71 | Alta y cambio de modo, flujos directos/de aprobación, ficha y compatibilidad con reservas existentes | Implementada |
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
| CP-08 | Validar fechas de reserva | Fechas coherentes | Inválido/Límite | La salida es igual o anterior a la entrada, o entrada en el pasado. Límite: Entrada hoy | Se rechaza la solicitud y no se guarda ninguna reserva | Alta |
| CP-09 | Restringir reserva a inquilinos | Perfil habilitado | Inválido | Usuario autenticado sin perfil de inquilino | Se rechaza la reserva y no se persiste | Alta |
| CP-10 | Paso de pago | Mostrar pago o recuperar el formulario | Válido / Inválido | Fechas válidas, salida no posterior a entrada o fechas ocupadas| Se muestra el pago con total o el formulario con error legible | Alta |
| CP-11 | Evitar reservas solapadas | Disponibilidad del inmueble | Inválido | Existe una reserva activa que coincide con las fechas solicitadas | Se rechaza el pago y no se crea otra reserva | Alta |
| CP-12 | Autenticar usuarios de prueba | Credenciales y roles inicializados | — | — | Descartado: los usuarios `renter` y `owner` eran temporales y se retira su inicialización. No se prueban | — |
| CP-13 | Lista de deseos | Persistencia e aislamiento por usuario | Válido | Dos usuarios guardan el mismo inmueble y uno lo quita | Solo se elimina la relación del usuario que lo quitó; el inmueble y el favorito del otro usuario siguen existiendo | Alta |
| CP-14 | Lista de deseos | Alta duplicada y validaciones | Válido / Inválido | Se agrega dos veces el mismo inmueble; usuario o inmueble inexistente; ID nulo al quitar | No se duplican favoritos; entradas inválidas se rechazan sin guardar cambios | Alta |
| CP-15 | Lista de deseos | Registro conservando el destino y la propiedad favorita | Válido | Invitado accede a favoritos o selecciona una estrella y completa el registro | Se crea la cuenta, se conserva el favorito si lo seleccionó y la sesión regresa a la lista | Alta |
| CP-16 | Lista de deseos | Acceso y protección de acciones | Inválido | Invitado solicita la lista o envía acciones sin sesión/CSRF; se proporciona un destino externo | El invitado pasa por registro; las acciones sin CSRF se rechazan y el destino externo se descarta | Alta |
| CP-17 | Lista de deseos | Vistas y navegación de favoritos | Válido | Lista vacía o con propiedades; visita de invitado a propiedades | Se muestra el estado correspondiente, controles de agregar/quitar y el enlace de registro con el inmueble seleccionado | Media |
| CP-18 | Confirmar reserva | Rechazo de fechas, política o inmueble inválidos | Inválido | Fechas nulas o pasadas, política de cancelación nula o propiedad inexistente | Se rechaza la reserva y no se persiste | Alta |
| CP-19 | Perfil | Consulta de reservas | Válido / Inválido | Usuario con perfil de inquilino, sin ese perfil o inexistente | Se devuelven las reservas del inquilino; en los demás casos se devuelve una lista vacía sin consultar reservas | Media |
| CP-20 | Autenticación | Identificación por email y asignación de roles | Válido / Inválido | Email registrado, nombre de usuario, usuario sin perfiles o inexistente | Se carga la cuenta solo por email y se devuelven sus roles; el nombre de usuario no autentica, y cuentas sin perfil o inexistentes se rechazan | Alta |
| CP-21 | Confirmar pago y redirigir | Resultado visible para el usuario | Válido | Reserva válida confirmada desde el controlador | Se guarda la reserva, se devuelve `redirect:/perfil` y se prepara el aviso de confirmación | Alta |
| CP-22 | Confirmar con fechas ya ocupadas | Error controlado sin página 500 | Inválido | Otra persona reserva esas fechas entre el paso de pago y la confirmación | Vuelve al formulario con el mensaje de error y no se guarda la reserva | Alta |
| CP-23 | Inmueble inexistente en la web | Error controlado | Inválido | `/reservar/{id}`, `/reservar/pago` o `/reservar/confirmar` con un id que no existe | Respuesta 404 y no se guarda nada | Media |
| CP-24 | Validar formato de la tarjeta (pago simulado) | Datos de pago con formato correcto | Válido / Inválido / Límite | Titular vacío, número con menos de 13 o más de 19 dígitos o con letras, CVV de 2 dígitos, caducidad con formato incorrecto o pasada. Límites: CVV de 4 dígitos, tarjeta que caduca este mes, número con espacios | Los datos incorrectos devuelven la vista `payment` con un mensaje y no se guarda nada; los correctos continúan con la reserva | Alta |
| CP-25 | Registro de usuarios | Validación, perfiles y alta segura | Válido / Inválido | Email nuevo, repetido o vacío; contraseñas iguales o distintas; perfiles válidos, vacíos o desconocidos | Se acepta cualquier email no vacío si no está repetido; se rechazan las demás entradas inválidas; la contraseña se cifra y se guardan los perfiles elegidos | Alta |
| CP-26 | Cifrado de contraseñas existentes | Contraseñas nunca en texto plano | Válido | Usuario con contraseña en texto plano y usuario con contraseña ya cifrada, al arrancar la aplicación | La de texto plano se cifra y sigue coincidiendo con la contraseña original; la ya cifrada no se vuelve a cifrar | Media |
| CP-27 | Lista de deseos | Persistencia e aislamiento por usuario | Válido | Dos usuarios guardan el mismo inmueble y uno lo quita | Solo se elimina la relación del usuario que lo quitó; el inmueble y el favorito del otro usuario siguen existiendo | Alta |
| CP-28 | Lista de deseos | Alta duplicada y validaciones | Válido / Inválido | Se agrega dos veces el mismo inmueble; usuario o inmueble inexistente; ID nulo al quitar | No se duplican favoritos; entradas inválidas se rechazan sin guardar cambios | Alta |
| CP-29 | Lista de deseos | Registro conservando el destino y la propiedad favorita | Válido | Invitado accede a favoritos o selecciona una estrella y completa el registro | Se crea la cuenta, se conserva el favorito si lo seleccionó y la sesión regresa a la lista | Alta |
| CP-30 | Lista de deseos | Acceso y protección de acciones | Inválido | Invitado solicita la lista o envía acciones sin sesión/CSRF; se proporciona un destino externo | El invitado pasa por registro; las acciones sin CSRF se rechazan y el destino externo se descarta | Alta |
| CP-31 | Lista de deseos | Vistas y navegación de favoritos | Válido | Lista vacía o con propiedades; visita de invitado a propiedades | Se muestra el estado correspondiente, controles de agregar/quitar y el enlace de registro con el inmueble seleccionado | Media |
| CP-32 | Confirmar reserva | Rechazo de fechas, política o inmueble inválidos | Inválido | Fechas nulas o pasadas, política de cancelación nula o propiedad inexistente | Se rechaza la reserva y no se persiste | Alta |
| CP-33 | Perfil | Consulta de reservas | Válido / Inválido | Usuario con perfil de inquilino, sin ese perfil o inexistente | Se devuelven las reservas del inquilino; en los demás casos se devuelve una lista vacía sin consultar reservas | Media |
| CP-34 | Autenticación | Identificación por email y asignación de roles | Válido / Inválido | Email registrado, nombre de usuario, usuario sin perfiles o inexistente | Se carga la cuenta solo por email y se devuelven sus roles; el nombre de usuario no autentica, y cuentas sin perfil o inexistentes se rechazan | Alta |
| CP-35 | Confirmar pago y redirigir | Resultado visible para el usuario | Válido | Reserva válida confirmada desde el controlador | Se guarda la reserva, se devuelve `redirect:/perfil` y se prepara el aviso de confirmación | Alta |
| CP-36 | Reservas | Estado de aprobación | Válido / Inválido | Reserva creada con el constructor existente o con estado explícito; intento de estado nulo | El flujo existente conserva estado aceptado; se puede crear una solicitud pendiente; no se permite estado nulo | Alta |
| CP-37 | Solicitar reserva | Crear solicitud pendiente y proteger disponibilidad | Válido / Inválido | Inquilino solicita fechas disponibles o que coinciden con solicitud pendiente/reserva activa | Se guarda solicitud pendiente no pagada; tanto la solicitud como el flujo de pago rechazan solapamientos | Alta |
| CP-38 | Vista del propietario | Consultar solicitudes pendientes de sus inmuebles | Válido / Inválido | Propietario autenticado accede a sus solicitudes; email vacío en la consulta del servicio | Se listan solo solicitudes pendientes asociadas al propietario; email inválido se rechaza | Alta |
| CP-39 | Control de acceso del propietario | Limitar acciones a solicitudes propias | Inválido | Se busca una solicitud pendiente con el ID y email de otro propietario | El servicio no devuelve la solicitud y rechaza el acceso | Alta |
| CP-40 | Decidir solicitud de reserva | Aceptar o rechazar una solicitud pendiente propia | Válido / Inválido | Propietario acepta/rechaza una solicitud pendiente; fechas ya ocupadas al aceptar | La decisión se persiste una vez; aceptar activa sin marcar pagada, rechazar la deja inactiva; un conflicto se rechaza | Alta |
| CP-41 | Protección de vista del propietario | Acceso por rol | Válido / Inválido | Propietario o inquilino autenticado solicita la vista de solicitudes | El propietario obtiene la vista y el inquilino recibe acceso denegado | Alta |
| CP-42 | Modo de reserva de inmueble | Persistencia, valor por defecto y cambio de modo | Válido / Inválido | Alta con modo omitido o explícito; propietario cambia el modo propio o ajeno; fila antigua sin modo | Se persisten ambos modos, el valor omitido/antiguo es directo y solo el propietario puede cambiarlo | Alta |
| CP-43 | Modo de reserva | Selección del flujo | Válido / Inválido | Se confirma reserva directa o se solicita aprobación; se intenta usar el flujo contrario | Directa crea reserva confirmada; bajo confirmación crea pendiente; el flujo incompatible se rechaza | Alta |
| CP-44 | Presentación del modo | Formularios y ficha | Válido | Propietario abre alta/edición y usuario consulta ficha o formulario de reserva | Se puede elegir modo en alta/edición y se muestra el modo aplicable | Media |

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
| Ciudad | Sin valor o en blanco (sin filtro); ciudad con coincidencias; ciudad válida sin coincidencias (resultado vacío) | No se ha definido una entrada inválida para el campo; una ciudad sin resultados no es inválida | CP-18, CP-19, CP-31 |
| Precio máximo, habitaciones mínimas y superficie mínima | Filtro omitido (sin restricción) o valor numérico que permite seleccionar inmuebles; se comprueba la igualdad con el límite | No se ha definido ni probado el tratamiento de valores negativos | CP-18, CP-20, CP-27 |
| Comodidades y normas booleanas | Filtro omitido (sin restricción) o `true` para exigir la característica | No se ha definido una partición inválida para estos booleanos | CP-18, CP-20 |
| Fechas de búsqueda | Ambas fechas omitidas; ambas presentes con `checkOut >= checkIn`, incluida la igualdad; una sola fecha se ignora | `checkOut < checkIn` no es un intervalo válido según el criterio acordado | CP-18, CP-28, CP-29 |
| Fotos al publicar | Formatos permitidos: PNG, JPEG/JPG, GIF y WEBP | Formato no permitido, como PDF | CP-02, CP-03 |
| Fechas de la reserva | Entrada desde hoy y salida posterior | Salida igual o anterior a la entrada; entrada en el pasado; fechas vacías | CP-08, CP-10, CP-18 |
| Disponibilidad del inmueble al reservar | Sin reservas activas que coincidan | Reserva activa que coincide con las fechas | CP-11, CP-22 |
| Perfil del usuario que reserva | Perfil de inquilino | Perfil de propietario o usuario sin perfil | CP-09, CP-20 |
| Datos de la solicitud de reserva | Inmueble existente y política indicada | Inmueble inexistente; política vacía | CP-18, CP-23 |
| Tarjeta de pago (simulado) | Titular con texto; 13-19 dígitos con o sin espacios; CVV de 3 o 4 dígitos; caducidad `AAAA-MM` no pasada | Titular vacío; menos de 13 dígitos o letras; CVV de 2 dígitos; caducidad con otro formato o pasada | CP-24 |

### Valores límite

| Dato / condición | Valores límite relevantes | Comportamiento esperado | Casos asociados |
|---|---|---|---|
| Precio máximo | Precio del inmueble igual al máximo: 80 € | El inmueble se incluye en los resultados | CP-27 |
| Habitaciones mínimas | Habitaciones del inmueble iguales al mínimo: 2 | El inmueble se incluye en los resultados | CP-27 |
| Superficie mínima | Superficie del inmueble igual al mínimo: 70 m² | El inmueble se incluye en los resultados | CP-27 |
| Fechas de búsqueda | `checkOut == checkIn`; `checkOut < checkIn` | Se acepta la igualdad; para una salida anterior se muestra un error y se conservan los filtros | CP-28 |
| Solapamiento de reservas | La reserva existente termina exactamente en `checkIn` | Se considera adyacente, no solapada, y el inmueble puede aparecer | CP-30 |
| Fecha de entrada de una reserva | Ayer / hoy | Ayer se rechaza; hoy se acepta | CP-08 |
| Noches de la estancia | 0 noches (salida = entrada), 1 noche, varias | 0 se rechaza; con 1 noche el total es el precio de una noche; con varias, noches x precio | CP-08, CP-10 |
| Reservas contiguas al reservar | Salida de una el mismo día que la entrada de otra | No cuenta como solape. En la búsqueda ya lo comprueba CP-30; al reservar queda pendiente (sección 11) | CP-11 |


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
| CP-07 | BookingServiceTest · `confirmarReservaValidaGuardaReservaPagadaYActivaConElPrecioDeLasNoches` | Unitaria | Se guarda una reserva activa y pagada con inmueble, inquilino, fechas y precio correctos | Implementada |
| CP-08 | BookingServiceTest · `confirmarReservaConSalidaIgualALaEntrada…`, `…SalidaAnteriorALaEntrada…`, `…EntradaEnElPasado…`, `confirmarReservaConEntradaHoyEsValido`, `calcularTotalSinFechasSeRechaza` | Unitaria | Fechas incoherentes se rechazan sin guardar; la entrada de hoy es válida | Implementada |
| CP-09 | BookingServiceTest · `usuarioSinPerfilDeInquilinoNoPuedeReservarYNoSeGuarda` | Unitaria | Un propietario no puede reservar | Implementada |
| CP-10 | BookingControllerTest · `pasoDePago…` (4 pruebas) y BookingServiceTest · `calcularTotalMultiplicaPrecioPorNoches` | Unitaria | Vista `payment` con total correcto o vista `reservation` con el mensaje real de error | Implementada |
| CP-11 | BookingServiceTest · `reservaQueSolapaConOtraActiva…` | Unitaria | Se rechaza una estancia que coincide con otra reserva activa | Implementada |
| CP-12 | `RentalPlatformApplicationTests.contextLoads` | Integración / smoke | La aplicación carga el contexto de Spring sin errores | Implementada |
| CP-13 | `HomeControllerTest.getListDevuelveLaVistaList` | Web / controlador | La ruta `/List` devuelve la vista `List`, añade `properties` al modelo y llama a `PropertyService.search(criteria)` | Implementada |
| CP-14 | `PropertyControllerTest.getPropertyConIdExistenteDevuelveDetalleConElInmuebleEnElModelo` | Web / controlador | La ruta de detalle devuelve `PropertyDetail` y entrega en el modelo la propiedad encontrada por `PropertyService.findById(id)` | Implementada |
| CP-15 | `PropertyControllerTest.getPropertyConIdInexistenteRedirigeAlListado` | Web / controlador | Si `PropertyService.findById(id)` devuelve `Optional.empty()`, la ruta responde con redirección a `/List` | Implementada |
| CP-16 | `PropertyListingIntegrationTest.listadoMuestraLosAlojamientosPersistidosEnLaBaseDeDatos` | Integración / web | La búsqueda real consulta H2 y Thymeleaf renderiza los inmuebles persistidos | Implementada |
| CP-17 | `PropertyListingIntegrationTest.cadaTarjetaEnlazaConElDetalleDelAlojamientoCorrespondiente`; `detalleMuestraInformacionDelAlojamientoYBotonReservar` | Integración / web | Los enlaces de tarjetas usan el ID del inmueble y la vista de detalle muestra información y el botón «Reservar» | Implementada |
| CP-18 | `PropertyListingIntegrationTest.filtroReduceElListado`; `filtroDeFechasSoloIncluyeAlojamientosDisponiblesYNoReservados` | Integración / web | Cada filtro del formulario reduce resultados; las fechas consideran disponibilidad y reservas activas | Implementada (13 casos de filtros individuales y 1 de fechas) |
| CP-19 | `PropertyListingIntegrationTest.listadoMuestraMensajeCuandoLosFiltrosNoEncuentranAlojamientos` | Integración / web | La plantilla muestra el mensaje de lista vacía cuando no hay coincidencias | Implementada |
| CP-20 | `PropertyListingIntegrationTest.filtroCombinadoSoloIncluyeAlojamientosQueCumplenTodosLosCriterios` | Integración / web | La búsqueda combina ciudad, precio máximo, habitaciones mínimas y piscina, excluyendo al inmueble que no cumple todos los criterios | Implementada |
| CP-21 | BookingControllerTest · `confirmarReservaValidaGuardaYRedirigeAlPerfilConAviso` | Unitaria | Devuelve `redirect:/perfil`, guarda la reserva y prepara el aviso | Implementada |
| CP-22 | BookingControllerTest · `confirmarCuandoLasFechasYaSeOcuparon…` | Unitaria | Vuelve al formulario con el mensaje y sin guardar (antes terminaba en error 500) | Implementada |
| CP-23 | BookingControllerTest · `formularioDeUnInmuebleQueNoExiste…`, `pasoDePagoDeUnInmuebleQueNoExiste…`, `confirmarUnInmuebleQueNoExiste…` | Unitaria | Respuesta 404 y nada guardado | Implementada |
| CP-24 | BookingControllerTest · 6 pruebas `…SeRechaza`, `tarjetaQueCaducaEsteMesSeAcepta`, `tarjetaConEspaciosYSinEspaciosSeAceptaIgual` | Unitaria | Formato de tarjeta: lo incorrecto vuelve a `payment` con mensaje y no guarda | Implementada |
| CP-25 | UserServiceTest; RegistrationControllerMvcTest | Unitaria / MVC | Email no vacío sin validación de formato, duplicados, contraseña cifrada, perfiles y confirmación de contraseña | Implementada |
| CP-27 | `PropertyListingIntegrationTest.filtroAceptaValoresIgualesALosLimitesIndicados` | Integración / web | Precio, habitaciones y superficie iguales a los límites solicitados siguen cumpliendo el filtro | Implementada |
| CP-28 | `PropertyServiceTest.searchPermiteFechasDeEntradaYSalidaIguales`; `PropertyServiceTest.searchRechazaSalidaAnteriorAEntradaSinConsultarRepositorio`; `PropertyListingIntegrationTest.filtroAceptaFechasDeEntradaYSalidaIguales`; `PropertyListingIntegrationTest.filtroConSalidaAnteriorMuestraErrorYConservaLasFechas` | Unitaria / integración | Se acepta la igualdad; si la salida es anterior, se muestra un error, se conservan los filtros y no se consulta el repositorio | Implementada |
| CP-29 | `PropertyServiceTest.searchIgnoraFechasCuandoSoloExisteUna`; `PropertyServiceTest.searchIgnoraFechasCuandoSoloExisteLaSalida` | Unitaria / servicio | Cuando solo existe entrada o solo existe salida, ambas fechas se envían como `null` al repositorio | Implementada |
| CP-30 | `PropertyListingIntegrationTest.reservaAdyacenteAlIntervaloSolicitadoNoImpideLaBusqueda` | Integración / persistencia | Una reserva que termina exactamente al comenzar el intervalo no se considera solapada | Implementada |
| CP-31 | `PropertyServiceTest.searchEliminaEspaciosDeLaCiudad`; `PropertyServiceTest.searchInterpretaCiudadEnBlancoComoSinFiltro` | Unitaria / servicio | La ciudad se recorta y una ciudad formada solo por espacios se interpreta como ausencia de filtro | Implementada |
| CP-32 | `PropertyListingIntegrationTest.detalleSinFotoNiDescripcionMuestraMensajesAlternativos` | Integración / web | El detalle sin foto ni descripción muestra mensajes alternativos y mantiene el botón de reserva | Implementada |
| CP-33 | `PropertyListingIntegrationTest.detalleSinFotoNiDescripcionMuestraMensajesAlternativos` | Integración / web | El detalle contiene enlaces visibles hacia `/List` y hacia `/` | Implementada |
| CP-34 | — | — | Retirado: los usuarios demo son temporales y no se prueban (ver sección 4, CP-12) | Descartado |
| CP-35 | WishlistWorkflowIntegrationTest.shouldPersistFavoritesSeparatelyAndKeepPropertyAfterRemovingOneFavorite | Integración | Los favoritos se persisten por usuario; quitar uno no borra el inmueble ni afecta al otro usuario | Implementada |
| CP-36 | UserWishlistServiceTest.shouldNotAddSamePersistedPropertyTwice; shouldRejectFavoriteForUnknownUserWithoutLookingUpProperty; shouldRejectFavoriteForUnknownPropertyWithoutSavingUser; shouldRejectNullPropertyIdWhenRemovingFavorite | Unitaria | Duplicados y entradas inválidas no producen cambios incorrectos | Implementada |
| CP-37 | WishlistWorkflowIntegrationTest.shouldRegisterLogInAndSaveThePropertySelectedByGuest; shouldSendGuestWishlistAccessThroughRegistrationAndReturnAfterSignup | Integración | El registro conserva el destino, la propiedad seleccionada cuando existe y crea una sesión autenticada | Implementada |
| CP-38 | WishlistWorkflowIntegrationTest.shouldRequireLoginAndCsrfForWishlistActions; shouldSendGuestWishlistAccessThroughRegistrationAndReturnAfterSignup | Integración | Las acciones sin CSRF se bloquean y los destinos externos de regreso se descartan | Implementada |
| CP-39 | WishlistWorkflowIntegrationTest.shouldShowFavoriteControlsAndRemoveFavoriteFromTheRenderedPages; shouldLinkGuestStarToRegistrationWithTheSelectedProperty | Integración | Se renderizan las vistas con y sin favoritos, controles de acción y enlace de registro | Implementada |
| CP-40 | BookingServiceTest.shouldRejectNullDatesWithoutSavingBooking; shouldRejectStayStartingInThePastWithoutSavingBooking; shouldRejectNullCancellationPolicyWithoutSavingBooking; shouldRejectUnknownPropertyWithoutSavingBooking | Unitaria | Se rechazan entradas inválidas de reserva sin persistir | Implementada |
| CP-41 | ProfileServiceTest.shouldReturnBookingsForRenter; shouldReturnNoBookingsForUserWithoutRenterProfile; shouldReturnNoBookingsForUnknownUser | Unitaria | La consulta de reservas del perfil depende de que exista un usuario con perfil de inquilino | Implementada |
| CP-42 | CustomUserDetailsServiceTest.shouldLoadUserWithBothAssignedRoles; shouldRejectUnknownUser; shouldRejectUserWithoutAssignedProfile | Unitaria | Se cargan roles de usuario y se rechazan identidades inexistentes o sin perfil | Implementada |
| CP-43 | BookingApprovalStatusTest.shouldKeepExistingBookingConstructorAccepted; shouldAllowCreatingBookingWithPendingApproval; shouldRejectNullApprovalStatus | Unitaria | El estado de aprobación se añade preservando el comportamiento actual de creación de reservas | Implementada |
| CP-44 | BookingServiceTest.shouldCreateUnpaidPendingRequestForRenter; shouldRejectRequestOverlappingAnotherPendingRequest; shouldRejectPaidFlowWhenDatesOverlapPendingRequest; BookingControllerTest.shouldCreateReservationRequestAndReturnToProfile; OwnerBookingDecisionIntegrationTest.shouldPersistTenantRequestAndCompleteOwnerAcceptanceFlow; shouldPersistTenantRequestAndCompleteOwnerRejectionFlow | Unitaria / Integración | Se crea la solicitud sin pago, ambos flujos rechazan solapamientos y la solicitud completa su ciclo de decisión | Implementada |
| CP-45 | BookingServiceTest.shouldListOnlyPendingRequestsForRequestedOwner; shouldRejectBlankOwnerEmailWhenListingRequests; OwnerBookingControllerTest.shouldShowPendingRequestsForAuthenticatedOwner | Unitaria | La vista obtiene las solicitudes pendientes filtradas por el email del propietario autenticado | Implementada |
| CP-46 | BookingServiceTest.shouldFindPendingRequestOnlyForItsOwner; shouldRejectPendingRequestOwnedBySomeoneElse | Unitaria | Una solicitud pendiente solo se encuentra si el inmueble pertenece al propietario indicado | Implementada |
| CP-47 | BookingServiceTest.shouldAcceptOwnedPendingRequestAndMarkItActiveButUnpaid; shouldRejectOwnedPendingRequestAndKeepItInactive; shouldNotAcceptRequestWhenDatesBecameUnavailable; OwnerBookingControllerTest.shouldAcceptRequestForAuthenticatedOwner; shouldRejectRequestForAuthenticatedOwner; OwnerBookingDecisionIntegrationTest.shouldPersistOwnerAcceptance; shouldPersistOwnerRejectionAndRejectDecisionByAnotherOwner; shouldPersistTenantRequestAndCompleteOwnerAcceptanceFlow; shouldPersistTenantRequestAndCompleteOwnerRejectionFlow | Unitaria / Integración | El propietario puede decidir solicitudes propias pendientes; se protege la disponibilidad y se persiste la decisión | Implementada |
| CP-48 | OwnerBookingDecisionIntegrationTest.shouldAllowOwnerAndDenyRenterOnOwnerRequestsPage | Integración | La vista de solicitudes queda restringida al rol de propietario | Implementada |
| CP-49 | OwnerBookingDecisionIntegrationTest.shouldDefaultPropertyToDirectAndPersistOwnerModeChangesWithoutChangingExistingBookings; shouldTreatLegacyPropertyWithoutModeAsDirect; shouldNotAllowOwnerToChangeAnotherOwnersPropertyMode; shouldPersistSelectedModeWhenOwnerCreatesProperty; shouldPreservePendingReservationWhenOwnerChangesModeToDirect | Integración | El modo queda persistido, es directo por defecto y su modificación no altera reservas ya creadas | Implementada |
| CP-50 | BookingServiceTest.shouldSaveBookingAsPaidWithTotalForStay; shouldCreateUnpaidPendingRequestForRenter; shouldRejectApprovalRequestWhenPropertyUsesDirectMode; shouldRejectDirectBookingWhenPropertyRequiresOwnerApproval; OwnerBookingDecisionIntegrationTest.shouldPersistTenantRequestAndCompleteOwnerAcceptanceFlow; shouldPersistTenantRequestAndCompleteOwnerRejectionFlow | Unitaria / Integración | El modo del inmueble determina el único flujo de reserva disponible | Implementada |
| CP-51 | OwnerBookingDecisionIntegrationTest.shouldShowReservationModeSelectorsOnlyToOwners; OwnerPropertyControllerTest.shouldShowEditFormForAuthenticatedOwner | Unitaria / Integración | Las vistas de alta y edición muestran el selector y restringen la edición al propietario | Implementada |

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
| `BookingServiceTest` (CP-08, CP-11): `verify(never()).save` tras `calculateTotal` | `calculateTotal` nunca guarda, así que la comprobación no podía fallar | Modificar: ahora se llama a `confirmPaidBooking`, que sí guarda | Resuelto |
| `BookingControllerTest` (CP-10): total con el servicio simulado | El test fijaba un total en el simulado y comprobaba el mismo valor: no probaba nada del código | Modificar: se usa el `BookingService` real con repositorios simulados (2 noches x 80 € = 160 €) | Resuelto |
| `RentalPlatformApplicationTests` (CP-12): `isAuthenticated()` | Siempre es `true` si `authenticate` no lanza excepción, y dependía de usuarios creados al arrancar | Sustituir por `






` (CP-20 y CP-42) | Resuelto |
| `RentalPlatformApplicationTests` (CP-12): roles de demo | Comprobaba datos que el propio código de arranque inserta | Eliminar: los usuarios de demo son temporales y no se prueban | Resuelto |
| Redirección tras pagar (CP-21) | No había prueba de `redirect:/perfil` ni del camino de error al confirmar | Añadir | Resuelto |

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
  - java:S6809 señaló llamadas internas a métodos transaccionales en `UserService` y `BookingService`. Se revisó el flujo de alta con favorito, consulta de favoritos, cálculo de precio y confirmación de reserva.
  - java:S1192 detectó literales repetidos en `HomeController` (clave `properties` y ruta `/listaDeseos`) y `UserService` (mensajes de email obligatorio y usuario inexistente). La corrección centraliza los textos sin cambiar sus valores.

- Pruebas añadidas o modificadas como consecuencia del análisis de calidad:
  - No se añadieron pruebas nuevas. Pasaron `UserServiceTest` (2), `UserWishlistServiceTest` (8), `BookingServiceTest` (12), `BookingControllerTest` (17) y `WishlistWorkflowIntegrationTest` (7): 46 pruebas, sin fallos.
  - Para java:S1192, pasaron `HomeControllerTest` (1), `UserServiceTest` (2), `UserWishlistServiceTest` (8) y `WishlistWorkflowIntegrationTest` (7): 18 pruebas, sin fallos. `package` también terminó correctamente con tests omitidos.
  - Las pruebas se ejecutaron con `-Djacoco.skip=true` por incompatibilidad de JaCoCo 0.8.12 con JDK 25; queda pendiente repetir `verify` en un entorno compatible y confirmar la incidencia como Fixed en Sonar.

> **La cobertura no se interpreta como un objetivo aislado.** Debe relacionarse con requisitos, casos de prueba, defectos que se pretende detectar y zonas relevantes del código.

---

## 11. Pendientes y evolución del plan

| Pendiente / mejora | Motivo | Prioridad | Responsable | Estado |
|---|---|---|---|---|
| Probar flujo HTTP completo | Es necesario comprobar que se puede navegar correctamente por la interfaz | Media | [responsable] | Pendiente |
| Probar con MockMvc que `/reservar/**` solo es accesible para inquilinos | La regla está en `SecurityConfig` y ningún test la comprueba | Media | [responsable] | Pendiente |
| Probar reservas contiguas (salida un día = entrada de otra) | Es un límite de la consulta del repositorio, que aquí está simulada | Baja | [responsable] | Pendiente |
| Repetir `./mvnw clean verify` con todas las pruebas integradas y actualizar la sección 9 y la 10.1 | La sección 9 (19/12/26, 29 tests) es anterior a las pruebas de pago, registro y cifrado; la 10.1 es del 01/12/26 (7 tests) | Alta | [responsable] | Pendiente |
| Hacer reproducible `contextLoads` sin `.env` | Falla en una máquina limpia; un `.env.example` sin secretos lo resolvería | Media | [responsable] | Pendiente |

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

- **Principales comportamientos protegidos:** 
  - Publicación de inmuebles, persistencia sin fotografías, asociación de fotografías, validación de formatos y comportamiento del controlador.
  - Reservas con pago simulado: fechas, solapes, perfil de inquilino, total, redirección y errores controlados; roles al iniciar sesión y registro.
- **Pruebas automatizadas relevantes:** 
  - `PropertyPublishServiceTest` y `PropertyControllerRedirectTest`, implementadas con JUnit y Mockito.
  - `BookingServiceTest`, `BookingControllerTest`, `CustomUserDetailsServiceTest` y `UserServiceTest`, sin Spring; solo `RentalPlatformApplicationTests` arranca el contexto.
- **Carencias actuales:** 
  - No se ha comprobado el flujo HTTP completo ni la protección de `/reservar/**` con `SecurityConfig`.
  - Los datos de ejecución de la sección 9 y la 10.1 son anteriores a las pruebas de reservas y login.
- **Próxima prioridad de pruebas:** 
  - Verificar los escenarios de error y ampliar la cobertura de los comportamientos relevantes.
- **Estado general:** 
  - En progreso.
