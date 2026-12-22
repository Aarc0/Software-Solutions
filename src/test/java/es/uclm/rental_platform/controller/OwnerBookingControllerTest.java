package es.uclm.rental_platform.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.Principal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import es.uclm.rental_platform.domain.Booking;
import es.uclm.rental_platform.service.BookingService;

class OwnerBookingControllerTest {

    private BookingService bookingService;
    private OwnerBookingController controller;

    @BeforeEach
    void setUp() {
        bookingService = mock(BookingService.class);
        controller = new OwnerBookingController(bookingService);
    }

    @Test
    void shouldShowPendingRequestsForAuthenticatedOwner() {
        Principal principal = () -> "owner@test.com";
        ExtendedModelMap model = new ExtendedModelMap();
        List<Booking> requests = List.of(mock(Booking.class));
        when(bookingService.findPendingRequestsForOwner(principal.getName())).thenReturn(requests);

        String view = controller.pendingRequests(principal, model);

        assertEquals("owner-booking-requests", view);
        assertEquals(requests, model.get("bookingRequests"));
        verify(bookingService).findPendingRequestsForOwner(principal.getName());
    }

    @Test
    void shouldAcceptRequestForAuthenticatedOwner() {
        Principal principal = () -> "owner@test.com";
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        String view = controller.acceptRequest(7L, principal, redirectAttributes);

        assertEquals("redirect:/propietario/solicitudes", view);
        assertEquals("Solicitud aceptada.", redirectAttributes.getFlashAttributes().get("ownerDecision"));
        verify(bookingService).acceptPendingRequest(7L, principal.getName());
    }

    @Test
    void shouldRejectRequestForAuthenticatedOwner() {
        Principal principal = () -> "owner@test.com";
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        String view = controller.rejectRequest(7L, principal, redirectAttributes);

        assertEquals("redirect:/propietario/solicitudes", view);
        assertEquals("Solicitud rechazada.", redirectAttributes.getFlashAttributes().get("ownerDecision"));
        verify(bookingService).rejectPendingRequest(7L, principal.getName());
    }
}
