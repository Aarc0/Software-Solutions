package es.uclm.rental_platform.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;
import java.util.List;

import es.uclm.rental_platform.service.UserService;

@Controller 
public class HomeController {

    private final UserService userService;

    public HomeController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/")
    public String home(){
        return "home";
    }
     @GetMapping("/login")
    public String login(){
        return "login";
  
    }@GetMapping("/Register")
    public String Register(){
        return "Register";
    }

    @PostMapping("/Register")
    public String register(@RequestParam String username,
                           @RequestParam String email,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           @RequestParam(required = false) List<String> roles,
                           Model model) {
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Las contraseñas no coinciden.");
            return "Register";
        }

        if (roles == null || roles.isEmpty()
                || roles.stream().anyMatch(role -> !role.equals("OWNER") && !role.equals("RENTER"))) {
            model.addAttribute("error", "Selecciona al menos un perfil válido.");
            return "Register";
        }

        try {
            userService.crear(email, password, username,
                    roles.contains("OWNER"), roles.contains("RENTER"));
            return "redirect:/login";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            return "Register";
        }
    }
    
    @GetMapping("/Formulary")
    public String Formulary(){
        return "Formulary";
    }
}
