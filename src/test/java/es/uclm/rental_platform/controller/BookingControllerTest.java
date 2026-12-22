package es.uclm.rental_platform.controller;

import java.security.Principal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import es.uclm.rental_platform.domain.Booking;
import es.uclm.rental_platform.domain.CancelPolicy;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.ReservationMode;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.BookingRepository;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;
import es.uclm.rental_platform.service.BookingService;

/**
 * Pruebas del controlador de reservas.
 * Se usa el BookingService REAL con repositorios simulados y reloj fijo, así los totales
 * y los mensajes salen de la lógica de verdad y no de algo que inventamos en el test.
 */
class BookingControllerTest {

    private static final String TITULAR = "Andrés Rojas";
    private static final String TARJETA = "6767 6767 6767 6767";
    private static final String CVV = "767";

    private BookingRepository bookingRepository;
    private BookingController controller;
    private Property property;
    private ExtendedModelMap model;
    private RedirectAttributesModelMap redirect;
    private Principal principal;
    private LocalDate today;
    private String caducidadValida;

    @BeforeEach
    void setUp() {
        bookingRepository = mock(BookingRepository.class);
        PropertyRepository propertyRepository = mock(PropertyRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-16T10:00:00Z"), ZoneId.of("UTC"));
        today = LocalDate.now(fixedClock);
        controller = new BookingController(
                new BookingService(bookingRepository, propertyRepository, userRepository, fixedClock));

        property = new Property(null, "Calle 1", "piso", 80.0, 75);
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(property));

        User inquilino = new User("renter@test.com", "hash", "Mario");
        inquilino.becomeRenter();
        when(userRepository.findByEmail("renter@test.com")).thenReturn(Optional.of(inquilino));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        model = new ExtendedModelMap();
        redirect = new RedirectAttributesModelMap();
        principal = () -> "renter@test.com";
        // El controlador compara la caducidad con la fecha real, así que usamos una de dentro de 2 años.
        caducidadValida = YearMonth.now().plusYears(2).toString();
    }

    /** Confirma con tarjeta correcta a menos que lo cambiemos en cada test. */
    private String confirmar(LocalDate entrada, LocalDate salida, String titular, String tarjeta,
            String caducidad, String cvv) {
        return controller.confirmPayment(1L, entrada, salida, CancelPolicy.REFUNDABLE,
                titular, tarjeta, caducidad, cvv, principal, model, redirect);
    }

    // fromulario

    @Test
    void formularioDeReservaMuestraLaVistaReservationConElInmuebleYLasPoliticas() {
        String vista = controller.reservationForm(1L, model);

        assertEquals("reservation", vista);
        assertSame(property, model.get("property"));
        assertNotNull(model.get("cancelPolicies"));
    }

    @Test
    void formularioDeUnInmuebleQueNoExisteDevuelve404() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.reservationForm(99L, model));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    // Pagos

    @Test
    void pasoDePagoConFechasValidasMuestraPagoConElTotalCalculado() {
        LocalDate entrada = today.plusDays(2);
        LocalDate salida = entrada.plusDays(2);

        String vista = controller.paymentForm(1L, entrada, salida, CancelPolicy.REFUNDABLE, model);

        assertEquals("payment", vista);
        assertEquals(160.0, model.get("total")); // 2 noches x 80 €
        assertSame(property, model.get("property"));
        assertEquals(entrada, model.get("startDate"));
        assertEquals(salida, model.get("endDate"));
        assertEquals(CancelPolicy.REFUNDABLE, model.get("cancelPolicy"));
    }

    @Test
    void pasoDePagoConSalidaIgualALaEntradaVuelveAlFormularioConMensaje() {
        LocalDate dia = today.plusDays(2);

        String vista = controller.paymentForm(1L, dia, dia, CancelPolicy.REFUNDABLE, model);

        assertEquals("reservation", vista);
        assertEquals("La fecha de salida debe ser posterior a la de entrada", model.get("errorMessage"));
        assertEquals(dia, model.get("startDate")); // conserva lo que escribió el usuario
    }

    @Test
    void pasoDePagoConFechasOcupadasVuelveAlFormularioConMensaje() {
        LocalDate entrada = today.plusDays(2);
        LocalDate salida = entrada.plusDays(2);
        when(bookingRepository.existsByProperty_IdAndActiveTrueAndStartDateLessThanAndEndDateGreaterThan(
                1L, salida, entrada)).thenReturn(true);

        String vista = controller.paymentForm(1L, entrada, salida, CancelPolicy.REFUNDABLE, model);

        assertEquals("reservation", vista);
        assertEquals("El inmueble ya está reservado para esas fechas", model.get("errorMessage"));
    }

    @Test
    void pasoDePagoDeUnInmuebleQueNoExisteDevuelve404() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.paymentForm(99L, today.plusDays(2), today.plusDays(3),
                        CancelPolicy.REFUNDABLE, model));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    // confirma tarjeta correcta

    @Test
    void confirmarReservaValidaGuardaYRedirigeAlPerfilConAviso() {
        String vista = confirmar(today.plusDays(2), today.plusDays(3), TITULAR, TARJETA, caducidadValida, CVV);

        assertEquals("redirect:/perfil", vista);
        verify(bookingRepository).save(any(Booking.class));
        assertNotNull(redirect.getFlashAttributes().get("bookingConfirmed"));
    }

    @Test
    void tarjetaConEspaciosYSinEspaciosSeAceptaIgual() {
        String vista = confirmar(today.plusDays(2), today.plusDays(3), TITULAR, "4242424242424242",
                caducidadValida, "1234");

        assertEquals("redirect:/perfil", vista); // también vale un CVV de 4 dígitos
    }

    // tarjeta con formato incorrecto

    private void comprobarQueSeRechazaLaTarjeta(String titular, String tarjeta, String caducidad, String cvv) {
        String vista = confirmar(today.plusDays(2), today.plusDays(3), titular, tarjeta, caducidad, cvv);

        assertEquals("payment", vista);
        assertNotNull(model.get("paymentError"));
        assertEquals(80.0, model.get("total")); // la página de pago vuelve a mostrar el total (1 noche x 80 €)
        verify(bookingRepository, never()).save(any(Booking.class));
        assertTrue(redirect.getFlashAttributes().isEmpty());
    }

    @Test
    void tarjetaSinTitularSeRechaza() {
        comprobarQueSeRechazaLaTarjeta("", TARJETA, caducidadValida, CVV);
    }

    @Test
    void tarjetaConPocosDigitosSeRechaza() {
        comprobarQueSeRechazaLaTarjeta(TITULAR, "4242 4242", caducidadValida, CVV);
    }

    @Test
    void tarjetaConLetrasSeRechaza() {
        comprobarQueSeRechazaLaTarjeta(TITULAR, "4242 4242 4242 42AB", caducidadValida, CVV);
    }

    @Test
    void cvvConDosDigitosSeRechaza() {
        comprobarQueSeRechazaLaTarjeta(TITULAR, TARJETA, caducidadValida, "12");
    }

    @Test
    void caducidadConFormatoIncorrectoSeRechaza() {
        comprobarQueSeRechazaLaTarjeta(TITULAR, TARJETA, "12/2030", CVV);
    }

    @Test
    void tarjetaCaducadaSeRechaza() {
        String mesPasado = YearMonth.now().minusMonths(1).toString();

        comprobarQueSeRechazaLaTarjeta(TITULAR, TARJETA, mesPasado, CVV);
    }

    @Test
    void tarjetaQueCaducaEsteMesSeAcepta() {
        // Límite: el mes actual todavía no ha caducado.
        String vista = confirmar(today.plusDays(2), today.plusDays(3), TITULAR, TARJETA,
                YearMonth.now().toString(), CVV);

        assertEquals("redirect:/perfil", vista);
    }

    // error en reserva

    @Test
    void confirmarCuandoLasFechasYaSeOcuparonVuelveAlFormularioSinGuardar() {
        // Caso real: otra persona reservó entre el paso 2 y el paso 3.
        LocalDate entrada = today.plusDays(2);
        LocalDate salida = entrada.plusDays(2);
        when(bookingRepository.existsByProperty_IdAndActiveTrueAndStartDateLessThanAndEndDateGreaterThan(
                1L, salida, entrada)).thenReturn(true);

        String vista = confirmar(entrada, salida, TITULAR, TARJETA, caducidadValida, CVV);

        assertEquals("reservation", vista);
        assertEquals("El inmueble ya está reservado para esas fechas", model.get("errorMessage"));
        assertNull(model.get("paymentError"));
        verify(bookingRepository, never()).save(any(Booking.class));
        assertTrue(redirect.getFlashAttributes().isEmpty());
    }

    @Test
    void confirmarUnInmuebleQueNoExisteDevuelve404SinGuardar() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.confirmPayment(99L, today.plusDays(2), today.plusDays(3), CancelPolicy.REFUNDABLE,
                        TITULAR, TARJETA, caducidadValida, CVV, principal, model, redirect));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldCreateReservationRequestAndReturnToProfile() {
        property.setReservationMode(ReservationMode.OWNER_APPROVAL);
        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = startDate.plusDays(2);
        Principal principal = () -> "renter@test.com";
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.requestBooking(1L, startDate, endDate, CancelPolicy.REFUNDABLE,
                principal, model, redirectAttributes);

        assertEquals("redirect:/perfil", view);
        assertEquals("Solicitud enviada al propietario para su aprobación.", redirectAttributes.getFlashAttributes().get("bookingRequested"));
        verify(bookingRepository).save(any(Booking.class));
    }
}
