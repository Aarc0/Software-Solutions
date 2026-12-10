package es.uclm.rental_platform.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import es.uclm.rental_platform.service.UserService;

@Controller
public class HomeController {

    private final UserService userService;

    public HomeController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/Register")
    public String register() {
        return "Register";
    }

    @GetMapping("/Formulary")
    public String formulary() {
        return "Formulary";
    }

    @GetMapping("/listaDeseos")
    public String listaDeseos(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        model.addAttribute("properties", userService.obtenerListaDeseos(userDetails.getUsername()));
        return "listaDeseos";
    }
}
