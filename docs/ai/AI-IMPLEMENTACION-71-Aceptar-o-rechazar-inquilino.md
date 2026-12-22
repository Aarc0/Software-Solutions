## Implementación de solicitudes de reserva y decisión del propietario

Esta ficha resume las funcionalidades y cambios incorporados en `feat/71-Aceptar-o-rechazar-inquilino`. La documentación específica de las pruebas está en [`AI-TESTING-71-Aceptar-o-rechazar-inquilino.md`](AI-TESTING-71-Aceptar-o-rechazar-inquilino.md).

### Backend

- **Estado de aprobación:** Se añadió `BookingApprovalStatus` con estados `PENDING`, `ACCEPTED` y `REJECTED`. `Booking` conserva el comportamiento del constructor existente (reserva aceptada) y permite crear explícitamente una solicitud pendiente. El estado nulo de filas antiguas se interpreta como aceptado.

- **Solicitud del inquilino:** `BookingService.requestBooking` valida fechas, política de cancelación, disponibilidad, perfil de inquilino y modo del inmueble. Si todo es válido, persiste una solicitud `PENDING`, inactiva y no pagada. `BookingController` la expone mediante `POST /reservar/solicitar`.

- **Decisión del propietario:** `BookingService.findPendingRequestsForOwner` lista solicitudes pendientes de los inmuebles del propietario. `acceptPendingRequest` y `rejectPendingRequest` solo actúan sobre solicitudes pendientes que pertenecen al email autenticado. Aceptar cambia el estado a aceptado y activa la reserva; rechazar cambia el estado a rechazado y la mantiene inactiva. La aceptación vuelve a comprobar los solapamientos.

- **Acceso y propiedad:** `OwnerBookingController` presenta y recibe las decisiones en `/propietario/solicitudes`, `/propietario/solicitudes/{bookingId}/aceptar` y `/propietario/solicitudes/{bookingId}/rechazar`. `SecurityConfig` protege las rutas con `ROLE_OWNER`. La verificación de propiedad también se hace en el servicio y en consultas del repositorio, de modo que no se depende únicamente de ocultar botones en la vista.

- **Modos de reserva:** Se añadió `ReservationMode` con `DIRECT` y `OWNER_APPROVAL`. `Property.reservationMode` se guarda como enum y el valor por defecto es `DIRECT`; las filas antiguas sin modo también se tratan como directas. `BookingService` permite el flujo de pago para `DIRECT` y el de solicitud para `OWNER_APPROVAL`, y rechaza el flujo incompatible.

- **Alta y edición del modo:** Al publicar, `PropertyService.crearParaPropietario` asigna el inmueble al propietario autenticado y persiste el modo elegido. `OwnerPropertyController` permite consultar y guardar el modo en `/properties/{propertyId}/edit`; `PropertyService` comprueba que el inmueble pertenezca al propietario antes de actualizarlo.

### Frontend

- **Vista del propietario:** `owner-booking-requests.html` muestra las solicitudes pendientes y ofrece acciones para aceptarlas o rechazarlas. La entrada a esta funcionalidad se presenta a propietarios.

- **Reserva:** `reservation.html` muestra el modo aplicable. En `DIRECT` ofrece continuar al pago; en `OWNER_APPROVAL` permite solicitar confirmación. Así la interfaz no presenta las dos acciones a la vez.

- **Ficha y modos:** `home.html` muestra el modo de cada inmueble y ofrece al propietario un acceso a editar el modo de sus inmuebles. `EditProperty.html` contiene el selector de edición.

- **Alta de inmueble:** `Formulary.html` incluye el modo de reserva y se adaptó al formulario de la rama de lista de deseos, con ciudad, calle, portal y piso. Se añadieron campos compatibles a `Property`; antes de persistir, esos componentes forman el valor de `address`, que sigue siendo la dirección única almacenada. Los campos nuevos admiten `null` para no exigir datos a inmuebles ya existentes.

### Persistencia y compatibilidad

- Las solicitudes pendientes se almacenan en la entidad de reserva con estado de aprobación, `active=false` y `paid=false`.
- Una decisión de aceptación o rechazo actualiza la reserva existente; no crea otra reserva.
- Cambiar el modo de un inmueble no altera las reservas o solicitudes que ya existían.
- El modo se guarda como texto (`EnumType.STRING`) y la columna queda nullable para que una fila antigua sin valor pueda cargarse como `DIRECT`.
- Los campos de dirección añadidos son nullable para que Hibernate pueda actualizar el esquema sin exigirlos a registros previos.
