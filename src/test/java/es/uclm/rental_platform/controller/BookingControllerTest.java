package es.uclm.rental_platform.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.Principal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import es.uclm.rental_platform.domain.CancelPolicy;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.service.BookingService;

class BookingControllerTest {

    private BookingService bookingService;
    private BookingController controller;
    private Property property;

    @BeforeEach
    void setUp() {
        bookingService = mock(BookingService.class);
        controller = new BookingController(bookingService);
        property = new Property(null, "Calle 1", "piso", 80.0, 75);
        when(bookingService.findProperty(1L)).thenReturn(property);
    }

    @Test
    void shouldShowPaymentStepWithReservationTotal() {
        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = startDate.plusDays(2);
        ExtendedModelMap model = new ExtendedModelMap();
        when(bookingService.calculateTotal(1L, startDate, endDate)).thenReturn(160.0);

        String view = controller.paymentForm(1L, startDate, endDate, CancelPolicy.REFUNDABLE, model);

        assertEquals("payment", view);
        assertEquals(160.0, model.get("total"));
        assertEquals(property, model.get("property"));
    }

    @Test
    void shouldReturnToReservationFormWhenDatesAreInvalid() {
        LocalDate startDate = LocalDate.now().plusDays(2);
        ExtendedModelMap model = new ExtendedModelMap();
        when(bookingService.calculateTotal(1L, startDate, startDate))
                .thenThrow(new IllegalArgumentException("La fecha de salida debe ser posterior a la de entrada"));

        String view = controller.paymentForm(1L, startDate, startDate, CancelPolicy.REFUNDABLE, model);

        assertEquals("reservation", view);
        assertEquals(property, model.get("property"));
        assertEquals(startDate, model.get("startDate"));
        assertEquals("La fecha de salida debe ser posterior a la de entrada", model.get("errorMessage"));
    }

    @Test
    void shouldConfirmReservationAndReturnToProfile() {
        LocalDate startDate = LocalDate.now().plusDays(2);
        LocalDate endDate = startDate.plusDays(2);
        Principal principal = () -> "renter@test.com";

        String view = controller.confirmPayment(1L, startDate, endDate, CancelPolicy.REFUNDABLE, principal);

        assertEquals("redirect:/perfil", view);
        verify(bookingService).confirmPaidBooking(
                principal.getName(), 1L, startDate, endDate, CancelPolicy.REFUNDABLE);
    }
}
