package es.uclm.rental_platform.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.stream.Stream;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Availability;
import es.uclm.rental_platform.domain.Booking;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:property-listing-tests;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
@Transactional
class PropertyListingIntegrationTest {

    private static final LocalDate CHECK_IN = LocalDate.of(2027, 6, 10);
    private static final LocalDate CHECK_OUT = LocalDate.of(2027, 6, 15);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private Property matchingProperty;
    private Property nonMatchingProperty;

    @BeforeEach
    void setUp() {
        // Arrange común: limpiar la base H2 y guardar alojamientos de prueba.
        entityManager.createQuery("delete from Booking").executeUpdate();
        entityManager.createQuery("delete from Availability").executeUpdate();
        propertyRepository.deleteAll();
        userRepository.deleteAll();

        matchingProperty = propertyRepository.saveAndFlush(property(
            "Toledo", "Calle Uno", 80.0, 2, 70,
            true, true, true, true, true, true, true, true, true));
        matchingProperty.setDescription("Apartamento luminoso junto al centro");
        matchingProperty = propertyRepository.saveAndFlush(matchingProperty);

        nonMatchingProperty = propertyRepository.saveAndFlush(property(
            "Madrid", "Calle Dos", 180.0, 1, 30,
            false, false, false, false, false, false, false, false, false));

        entityManager.persist(availability(matchingProperty, CHECK_IN.minusDays(1), CHECK_OUT.plusDays(1)));
        entityManager.flush();
    }

    @Test
    void listadoMuestraLosAlojamientosPersistidosEnLaBaseDeDatos() throws Exception {
        // Act: solicitar el listado sin filtros.
        mockMvc.perform(get("/List"))
            // Assert: comprobar que la vista renderiza los datos guardados en H2.
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Toledo, Calle Uno")))
            .andExpect(content().string(containsString("Madrid, Calle Dos")));
    }

    @Test
    void cadaTarjetaEnlazaConElDetalleDelAlojamientoCorrespondiente() throws Exception {
        // Act: renderizar el listado con las dos propiedades persistidas.
        mockMvc.perform(get("/List"))
            // Assert: comprobar que cada tarjeta enlaza al ID de su propiedad.
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("href=\"/property/" + matchingProperty.getId() + "\"")))
            .andExpect(content().string(containsString("href=\"/property/" + nonMatchingProperty.getId() + "\"")));
    }

    @Test
    void detalleMuestraInformacionDelAlojamientoYBotonReservar() throws Exception {
        // Act: solicitar el detalle de una propiedad existente.
        mockMvc.perform(get("/property/{id}", matchingProperty.getId()))
            // Assert: comprobar información renderizada y botón de reserva.
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Toledo, Calle Uno")))
            .andExpect(content().string(containsString("Apartamento luminoso junto al centro")))
            .andExpect(content().string(containsString("Reservar")));
    }

    @ParameterizedTest(name = "el filtro {0} deja solo la propiedad que lo cumple")
    @MethodSource("singlePropertyFilters")
    void filtroReduceElListado(String queryParameter) throws Exception {
        // Arrange: queryParameter identifica el filtro y su valor válido.
        // Act: solicitar el listado usando ese filtro.
        mockMvc.perform(get("/List").param(queryParameter, filterValue(queryParameter)))
            // Assert: aparece la propiedad que cumple y se excluye la otra.
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Toledo, Calle Uno")))
            .andExpect(content().string(not(containsString("Madrid, Calle Dos"))));
    }

    @Test
    void filtroCombinadoSoloIncluyeAlojamientosQueCumplenTodosLosCriterios() throws Exception {
        // Arrange: las dos propiedades existentes ya diferencian ciudad, precio,
        // habitaciones y comodidades.
        mockMvc.perform(get("/List")
                .param("city", "Toledo")
                .param("maxPrice", "80")
                .param("minRooms", "2")
                .param("pool", "true"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Toledo, Calle Uno")))
            .andExpect(content().string(not(containsString("Madrid, Calle Dos"))));
    }

    @Test
    void filtroAceptaValoresIgualesALosLimitesIndicados() throws Exception {
        mockMvc.perform(get("/List")
                .param("maxPrice", "80")
                .param("minRooms", "2")
                .param("minSurface", "70"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Toledo, Calle Uno")))
            .andExpect(content().string(not(containsString("Madrid, Calle Dos"))));
    }

    @Test
    void filtroAceptaFechasDeEntradaYSalidaIguales() throws Exception {
        mockMvc.perform(get("/List")
                .param("checkIn", CHECK_IN.toString())
                .param("checkOut", CHECK_IN.toString()))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Toledo, Calle Uno")))
            .andExpect(content().string(not(containsString("No hay alojamientos que coincidan"))));
    }

    @Test
    void filtroConSalidaAnteriorMuestraErrorYConservaLasFechas() throws Exception {
        mockMvc.perform(get("/List")
                .param("checkIn", CHECK_OUT.toString())
                .param("checkOut", CHECK_IN.toString()))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString(
                "La fecha de salida no puede ser anterior a la de entrada.")))
            .andExpect(content().string(containsString("value=\"2027-06-15\"")))
            .andExpect(content().string(containsString("value=\"2027-06-10\"")))
            .andExpect(content().string(not(containsString("No hay alojamientos que coincidan"))));
    }

    static Stream<Arguments> singlePropertyFilters() {
        return Stream.of(
            Arguments.of("city"),
            Arguments.of("maxPrice"),
            Arguments.of("minRooms"),
            Arguments.of("minSurface"),
            Arguments.of("pool"),
            Arguments.of("wifi"),
            Arguments.of("garage"),
            Arguments.of("terrace"),
            Arguments.of("airCon"),
            Arguments.of("petsAllowed"),
            Arguments.of("canSmoke"),
            Arguments.of("onlyGirls"),
            Arguments.of("onlyBoys")
        );
    }

    @Test
    void filtroDeFechasSoloIncluyeAlojamientosDisponiblesYNoReservados() throws Exception {
        // Arrange: añadir un inmueble disponible, pero con una reserva activa que se solapa.
        Property bookedProperty = propertyRepository.saveAndFlush(property(
            "Cuenca", "Calle Tres", 90.0, 2, 65,
            true, true, true, true, true, true, true, true, true));
        entityManager.persist(availability(bookedProperty, CHECK_IN.minusDays(1), CHECK_OUT.plusDays(1)));

        User renterUser = new User("renter@test.local", "password", "Test renter");
        renterUser.becomeRenter();
        User savedRenterUser = userRepository.saveAndFlush(renterUser);
        Booking booking = new Booking(bookedProperty, savedRenterUser.getRenter(), CHECK_IN, CHECK_OUT);
        booking.setActive(true);
        entityManager.persist(booking);
        entityManager.flush();

        // Act: buscar para el intervalo que se solapa con la reserva.
        mockMvc.perform(get("/List")
                .param("checkIn", CHECK_IN.toString())
                .param("checkOut", CHECK_OUT.toString()))
            // Assert: conservar la propiedad disponible y excluir las demás.
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Toledo, Calle Uno")))
            .andExpect(content().string(not(containsString("Cuenca, Calle Tres"))))
            .andExpect(content().string(not(containsString("Madrid, Calle Dos"))));
    }

    @Test
    void reservaAdyacenteAlIntervaloSolicitadoNoImpideLaBusqueda() throws Exception {
        // Arrange: la reserva termina exactamente el día de entrada.
        Property adjacentProperty = propertyRepository.saveAndFlush(property(
            "Cuenca", "Calle Cuatro", 95.0, 2, 65,
            true, true, true, true, true, true, true, true, true));
        entityManager.persist(availability(adjacentProperty, CHECK_IN.minusDays(5), CHECK_OUT.plusDays(5)));

        User renterUser = new User("adjacent@test.local", "password", "Adjacent renter");
        renterUser.becomeRenter();
        User savedRenterUser = userRepository.saveAndFlush(renterUser);
        Booking booking = new Booking(
            adjacentProperty,
            savedRenterUser.getRenter(),
            CHECK_IN.minusDays(3),
            CHECK_IN);
        booking.setActive(true);
        entityManager.persist(booking);
        entityManager.flush();

        // Act y Assert: el límite adyacente no solapa el intervalo solicitado.
        mockMvc.perform(get("/List")
                .param("checkIn", CHECK_IN.toString())
                .param("checkOut", CHECK_OUT.toString()))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Toledo, Calle Uno")))
            .andExpect(content().string(containsString("Cuenca, Calle Cuatro")));
    }

    @Test
    void detalleSinFotoNiDescripcionMuestraMensajesAlternativos() throws Exception {
        // Arrange
        matchingProperty.setDescription(null);
        matchingProperty = propertyRepository.saveAndFlush(matchingProperty);

        mockMvc.perform(get("/property/{id}", matchingProperty.getId()))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Este alojamiento no tiene fotos")))
            .andExpect(content().string(containsString("El propietario todavía no ha añadido una descripción.")))
            .andExpect(content().string(containsString("href=\"/List\"")))
            .andExpect(content().string(containsString("href=\"/\"")))
            .andExpect(content().string(containsString("Reservar")));
    }

    @Test
    void listadoMuestraMensajeCuandoLosFiltrosNoEncuentranAlojamientos() throws Exception {
        // Act: buscar una ciudad que no existe entre los datos preparados.
        mockMvc.perform(get("/List").param("city", "Ciudad inexistente"))
            // Assert: mostrar el estado vacío y no mostrar propiedades.
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("No hay alojamientos que coincidan")))
            .andExpect(content().string(not(containsString("Toledo, Calle Uno"))))
            .andExpect(content().string(not(containsString("Madrid, Calle Dos"))));
    }

    private static String filterValue(String parameter) {
        return switch (parameter) {
            case "city" -> "Toledo";
            case "maxPrice" -> "100";
            case "minRooms" -> "2";
            case "minSurface" -> "60";
            default -> "true";
        };
    }

    private static Property property(
        String city, String street, double price, int rooms, int surface,
        boolean pool, boolean wifi, boolean garage, boolean terrace, boolean airCon,
        boolean petsAllowed, boolean canSmoke, boolean onlyGirls, boolean onlyBoys) {
        Property property = new Property(null, city + ", " + street, "Piso", price, surface);
        property.setCity(city);
        property.setStreet(street);
        property.setRooms(rooms);
        property.setPool(pool);
        property.setWifi(wifi);
        property.setGarage(garage);
        property.setTerrace(terrace);
        property.setAirCon(airCon);
        property.setPetsAllowed(petsAllowed);
        property.setCanSmoke(canSmoke);
        property.setOnlyGirls(onlyGirls);
        property.setOnlyBoys(onlyBoys);
        return property;
    }

    private static Availability availability(Property property, LocalDate start, LocalDate finish) {
        Availability availability = new Availability();
        ReflectionTestUtils.setField(availability, "property", property);
        ReflectionTestUtils.setField(availability, "startDate", start);
        ReflectionTestUtils.setField(availability, "finishDate", finish);
        return availability;
    }
}
