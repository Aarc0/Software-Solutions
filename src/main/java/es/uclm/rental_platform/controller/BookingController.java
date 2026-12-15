package es.uclm.rental_platform.controller;

import java.security.Principal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.uclm.rental_platform.domain.CancelPolicy;
import es.uclm.rental_platform.service.BookingService;

/** Presenta el formulario de reserva y el paso de pago simulado. */
@Controller
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/reservar/{propertyId}")
    public String reservationForm(@PathVariable Long propertyId, Model model) {
        model.addAttribute("property", bookingService.findProperty(propertyId));
        model.addAttribute("cancelPolicies", CancelPolicy.values());
        return "reservation";
    }

    @PostMapping("/reservar/pago")
    public String paymentForm(@RequestParam Long propertyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam CancelPolicy cancelPolicy, Model model) {
        model.addAttribute("property", bookingService.findProperty(propertyId));
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("cancelPolicy", cancelPolicy);
        try {
            model.addAttribute("total", bookingService.calculateTotal(propertyId, startDate, endDate));
        } catch (IllegalArgumentException exception) {
            model.addAttribute("cancelPolicies", CancelPolicy.values());
            model.addAttribute("errorMessage", exception.getMessage());
            return "reservation";
        }
        return "payment";
    }

    @PostMapping("/reservar/confirmar")
    public String confirmPayment(@RequestParam Long propertyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam CancelPolicy cancelPolicy, Principal principal) {
        bookingService.confirmPaidBooking(principal.getName(), propertyId, startDate, endDate, cancelPolicy);
        return "redirect:/perfil";
    }
}
