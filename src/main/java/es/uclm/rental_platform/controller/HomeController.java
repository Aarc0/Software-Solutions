package es.uclm.rental_platform.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;

import es.uclm.rental_platform.service.PropertyService;

@Controller 
public class HomeController {

    private final PropertyService propertyService;

    public HomeController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @GetMapping("/")
    public String home(Model model){
        model.addAttribute("properties", propertyService.findAll());
        return "home";
    }
     @GetMapping("/login")
    public String login(){
        return "login";
  
    }@GetMapping("/Register")
    public String Register(){
        return "Register";
    }
    
    @GetMapping("/Formulary")
    public String Formulary(){
        return "Formulary";
    }
}
