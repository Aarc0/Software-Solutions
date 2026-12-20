package es.uclm.rental_platform.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import es.uclm.rental_platform.domain.ReservationMode;
import es.uclm.rental_platform.service.PropertyService;

/** Allows a property owner to change the reservation mode of their own property. */
@Controller
public class OwnerPropertyController {

    private final PropertyService propertyService;

    public OwnerPropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @GetMapping("/properties/{propertyId}/edit")
    public String editReservationMode(@PathVariable Long propertyId, Principal principal, Model model) {
        try {
            model.addAttribute("property", propertyService.findOwnedProperty(propertyId, principal.getName()));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("reservationModes", ReservationMode.values());
        return "EditProperty";
    }

    @PostMapping("/properties/{propertyId}/edit")
    public String updateReservationMode(@PathVariable Long propertyId,
            @RequestParam ReservationMode reservationMode,
            Principal principal, Model model) {
        try {
            propertyService.updateReservationMode(propertyId, principal.getName(), reservationMode);
            return "redirect:/";
        } catch (IllegalArgumentException exception) {
            try {
                model.addAttribute("property", propertyService.findOwnedProperty(propertyId, principal.getName()));
            } catch (IllegalArgumentException notOwned) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
            model.addAttribute("reservationModes", ReservationMode.values());
            model.addAttribute("errorMessage", exception.getMessage());
            return "EditProperty";
        }
    }
}
