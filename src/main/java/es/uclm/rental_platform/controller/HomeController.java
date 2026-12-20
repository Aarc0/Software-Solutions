package es.uclm.rental_platform.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.uclm.rental_platform.domain.PropertySearchCriteria;
import es.uclm.rental_platform.service.PropertyService;
import es.uclm.rental_platform.service.UserService;

@Controller
public class HomeController {

    private final PropertyService propertyService;
    private final UserService userService;

    public HomeController(PropertyService propertyService, UserService userService) {
        this.propertyService = propertyService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("properties", propertyService.findAll());
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/Register")
    public String registerPage() {
        return "Register";
    }

    @PostMapping("/Register")
    public String register(@RequestParam String usuarioemail,
            @RequestParam String email,
            @RequestParam String contrasena,
            Model model) {
        try {
            String name = (usuarioemail != null && !usuarioemail.isBlank()) ? usuarioemail : "Usuario";
            userService.crear(email, contrasena, name);
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "No se pudo registrar: " + e.getMessage());
            return "Register";
        }
    }

    @GetMapping("/Formulary")
    public String formulary() {
        return "Formulary";
    }

    @GetMapping("/List")
    public String List(@ModelAttribute("filters") PropertySearchCriteria filters, Model model){
        try {
            model.addAttribute("properties", propertyService.search(filters));
        } catch (IllegalArgumentException exception) {
            model.addAttribute("properties", List.of());
            model.addAttribute("errorMessage", exception.getMessage());
        }
        return "List";
    }
    
}
