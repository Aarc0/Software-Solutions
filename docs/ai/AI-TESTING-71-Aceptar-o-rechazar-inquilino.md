## Aceptar o rechazar solicitudes de reserva
### Tests

Se añadieron y ampliaron pruebas JUnit para proteger los estados de reserva, los dos flujos, la propiedad de las solicitudes, los conflictos de fechas y el acceso del propietario. Las pruebas unitarias usan Mockito para aislar servicios y controladores. `OwnerBookingDecisionIntegrationTest` utiliza Spring Boot, MockMvc y H2 para comprobar la persistencia, las rutas, las vistas y la seguridad del flujo completo.

Entre los comportamientos comprobados están:

- El constructor previo sigue creando reservas aceptadas; las solicitudes nuevas se guardan pendientes, inactivas y sin pagar.
- El propietario puede aceptar o rechazar solicitudes propias; otro propietario no puede gestionarlas.
- No se aceptan solicitudes si las fechas ya están ocupadas ni se permiten solicitudes y reservas solapadas.
- El modo directo permite confirmar y pagar; el modo bajo confirmación crea una solicitud pendiente. El flujo contrario se rechaza.
- El modo directo se aplica por defecto, se persiste un cambio de modo y las reservas existentes mantienen sus estados.
- Los selectores y las acciones correctas aparecen en las vistas correspondientes, y el inquilino no puede acceder a la edición del inmueble.

Las clases principales son `BookingApprovalStatusTest`, `BookingServiceTest`, `BookingControllerTest`, `OwnerBookingControllerTest`, `OwnerPropertyControllerTest`, `PropertyControllerRedirectTest` y `OwnerBookingDecisionIntegrationTest`.

### Comprobación

Para ejecutar todos los tests desde la raíz del proyecto:

```bash
./mvnw test
```

Para ejecutar solo la integración del flujo del propietario:

```bash
./mvnw -Dtest=OwnerBookingDecisionIntegrationTest test
```

La última ejecución completa terminó con **49 tests, 0 fallos, 0 errores y 0 omitidos**. La integración específica pasó **13 tests**. La primera ejecución completa dentro del sandbox no pudo iniciar Mockito porque Byte Buddy no consiguió adjuntar su agente a la JVM; al repetir Maven con los permisos requeridos, la suite terminó correctamente. También se compiló el proyecto con `./mvnw -q -DskipTests compile`.

### Cobertura pendiente

El formulario de publicación se adaptó al de la rama de lista de deseos. Ahora recibe ciudad, calle, portal y piso, y `Property` compone la dirección antes de persistirla. Aunque la suite prueba la publicación y renderiza el formulario, falta una prueba que envíe esos cuatro campos y compruebe la dirección resultante. Tampoco se ha hecho una comprobación manual de la interfaz en navegador.

La relación de casos de prueba está en [`docs/testing/TEST_PLAN.md`](../../testing/TEST_PLAN.md), CP-13 a CP-21.
