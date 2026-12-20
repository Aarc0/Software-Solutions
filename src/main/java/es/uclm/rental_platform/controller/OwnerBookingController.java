package es.uclm.rental_platform.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import es.uclm.rental_platform.service.BookingService;

/** Displays pending reservation requests for the authenticated property owner. */
@Controller
public class OwnerBookingController {

    private final BookingService bookingService;

    public OwnerBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/propietario/solicitudes")
    public String pendingRequests(Principal principal, Model model) {
        model.addAttribute("bookingRequests", bookingService.findPendingRequestsForOwner(principal.getName()));
        return "owner-booking-requests";
    }
}
