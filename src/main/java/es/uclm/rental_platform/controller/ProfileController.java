/*
 * Rental Platform
 * Proyecto académico de Ingeniería del Software.
 */
package es.uclm.rental_platform.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import es.uclm.rental_platform.service.ProfileService;

/** Atiende la página de perfil del usuario autenticado. */
@Controller
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/perfil")
    public String profile(Principal principal, Model model) {
        // El nombre de usuario de Spring Security es el email registrado.
        model.addAttribute("bookings", profileService.findBookingsForUser(principal.getName()));
        return "profile";
    }
}
