package es.uclm.rental_platform.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import es.uclm.rental_platform.domain.Booking;
import es.uclm.rental_platform.domain.CancelPolicy;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.BookingRepository;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;

/**
 * Pruebas de BookingService. Solo se simulan los repositorios y el reloj está fijo:
 * "hoy" es siempre el 16/12/2026, así los tests dan el mismo resultado cualquier día.
 */
class BookingServiceTest {

    private BookingRepository bookingRepository;
    private BookingService bookingService;
    private Property property;
    private User renterUser;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        bookingRepository = mock(BookingRepository.class);
        PropertyRepository propertyRepository = mock(PropertyRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-16T10:00:00Z"), ZoneId.of("UTC"));
        today = LocalDate.now(fixedClock);
        bookingService = new BookingService(bookingRepository, propertyRepository, userRepository, fixedClock);

        // Un inmueble de 80 € por noche y un usuario que es inquilino.
        property = new Property(null, "Calle 1", "piso", 80.0, 75);
        when(propertyRepository.findById(1L)).thenReturn(Optional.of(property));

        renterUser = new User("renter@test.com", "hashed", "Ana");
        renterUser.becomeRenter();
        when(userRepository.findByEmail("renter@test.com")).thenReturn(Optional.of(renterUser));

        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    // ---------- CP-07: confirmar reserva ----------

    @Test
    void confirmarReservaValidaGuardaReservaPagadaYActivaConElPrecioDeLasNoches() {
        LocalDate entrada = today.plusDays(3);
        LocalDate salida = entrada.plusDays(4);

        Booking reserva = bookingService.confirmPaidBooking("renter@test.com", 1L, entrada, salida,
                CancelPolicy.REFUNDABLE);

        assertEquals(320.0, reserva.getTotalPrice()); // 4 noches x 80 €
        assertEquals(CancelPolicy.REFUNDABLE, reserva.getCancelPolicy());
        assertTrue(reserva.isActive());
        assertTrue(reserva.isPaid());
        assertSame(property, reserva.getProperty());
        assertSame(renterUser.getRenter(), reserva.getRenter());
        assertEquals(entrada, reserva.getStartDate());
        assertEquals(salida, reserva.getEndDate());
        verify(bookingRepository).save(reserva);
    }

    @Test
    void confirmarReservaConEntradaHoyEsValido() {
        // Límite: la fecha de entrada de hoy NO es "pasado".
        Booking reserva = bookingService.confirmPaidBooking("renter@test.com", 1L, today, today.plusDays(1),
                CancelPolicy.NON_REFUNDABLE);

        assertEquals(80.0, reserva.getTotalPrice());
        verify(bookingRepository).save(reserva);
    }

    // ---------- CP-08: fechas ----------

    @Test
    void confirmarReservaConSalidaIgualALaEntradaSeRechazaYNoSeGuarda() {
        LocalDate dia = today.plusDays(2);

        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 1L, dia, dia, CancelPolicy.REFUNDABLE));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void confirmarReservaConSalidaAnteriorALaEntradaSeRechazaYNoSeGuarda() {
        LocalDate entrada = today.plusDays(5);

        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 1L, entrada, entrada.minusDays(1), CancelPolicy.REFUNDABLE));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void confirmarReservaConEntradaEnElPasadoSeRechazaYNoSeGuarda() {
        LocalDate ayer = today.minusDays(1);

        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 1L, ayer, ayer.plusDays(3), CancelPolicy.REFUNDABLE));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void calcularTotalSinFechasSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> bookingService.calculateTotal(1L, null, null));
    }

    // ---------- CP-10: cálculo del total ----------

    @Test
    void calcularTotalMultiplicaPrecioPorNoches() {
        double total = bookingService.calculateTotal(1L, today.plusDays(2), today.plusDays(5));

        assertEquals(240.0, total); // 3 noches x 80 €
    }

    // ---------- CP-09: solo inquilinos ----------

    @Test
    void usuarioSinPerfilDeInquilinoNoPuedeReservarYNoSeGuarda() {
        UserRepository otroRepositorio = mock(UserRepository.class);
        PropertyRepository propiedades = mock(PropertyRepository.class);
        when(propiedades.findById(1L)).thenReturn(Optional.of(property));
        User propietario = new User("owner@test.com", "hashed", "Luis");
        propietario.becomeOwner();
        when(otroRepositorio.findByEmail("owner@test.com")).thenReturn(Optional.of(propietario));
        BookingService servicio = new BookingService(bookingRepository, propiedades, otroRepositorio,
                Clock.fixed(Instant.parse("2026-12-16T10:00:00Z"), ZoneId.of("UTC")));

        assertThrows(IllegalArgumentException.class, () -> servicio.confirmPaidBooking(
                "owner@test.com", 1L, today.plusDays(2), today.plusDays(3), CancelPolicy.NON_REFUNDABLE));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    // ---------- CP-11: solapes ----------

    @Test
    void reservaQueSolapaConOtraActivaSeRechazaYNoSeGuarda() {
        LocalDate entrada = today.plusDays(2);
        LocalDate salida = entrada.plusDays(2);
        when(bookingRepository.existsByProperty_IdAndActiveTrueAndStartDateLessThanAndEndDateGreaterThan(
                1L, salida, entrada)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 1L, entrada, salida, CancelPolicy.REFUNDABLE));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    // ---------- CP-13: datos incorrectos ----------

    @Test
    void confirmarReservaDeUnInmuebleQueNoExisteSeRechazaYNoSeGuarda() {
        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 99L, today.plusDays(2), today.plusDays(3), CancelPolicy.REFUNDABLE));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void confirmarReservaSinPoliticaDeCancelacionSeRechazaYNoSeGuarda() {
        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 1L, today.plusDays(2), today.plusDays(3), null));

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectNullDatesWithoutSavingBooking() {
        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 1L, null, LocalDate.of(2026, 12, 20), CancelPolicy.REFUNDABLE));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectStayStartingInThePastWithoutSavingBooking() {
        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 1L, LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 20),
                CancelPolicy.REFUNDABLE));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectNullCancellationPolicyWithoutSavingBooking() {
        LocalDate startDate = LocalDate.of(2026, 12, 20);
        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 1L, startDate, startDate.plusDays(1), null));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void shouldRejectUnknownPropertyWithoutSavingBooking() {
        when(propertyRepository.findById(99L)).thenReturn(Optional.empty());
        LocalDate startDate = LocalDate.of(2026, 12, 20);

        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(
                "renter@test.com", 99L, startDate, startDate.plusDays(1), CancelPolicy.REFUNDABLE));
        verify(bookingRepository, never()).save(any(Booking.class));
    }
}
