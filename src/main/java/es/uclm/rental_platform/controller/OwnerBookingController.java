package es.uclm.rental_platform.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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

    @PostMapping("/propietario/solicitudes/{bookingId}/aceptar")
    public String acceptRequest(@PathVariable Long bookingId, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            bookingService.acceptPendingRequest(bookingId, principal.getName());
            redirectAttributes.addFlashAttribute("ownerDecision", "Solicitud aceptada.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("decisionError", exception.getMessage());
        }
        return "redirect:/propietario/solicitudes";
    }

    @PostMapping("/propietario/solicitudes/{bookingId}/rechazar")
    public String rejectRequest(@PathVariable Long bookingId, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            bookingService.rejectPendingRequest(bookingId, principal.getName());
            redirectAttributes.addFlashAttribute("ownerDecision", "Solicitud rechazada.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("decisionError", exception.getMessage());
        }
        return "redirect:/propietario/solicitudes";
    }
}
