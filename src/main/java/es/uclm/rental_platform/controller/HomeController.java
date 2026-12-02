package es.uclm.rental_platform.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller 
public class HomeController {
    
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
    
    @GetMapping("/Formulary")
    public String Formulary(){
        return "Formulary";

    }@GetMapping("/listaDeseos")
    public String listaDeseos(){
        return "listaDeseos";
    }
}
