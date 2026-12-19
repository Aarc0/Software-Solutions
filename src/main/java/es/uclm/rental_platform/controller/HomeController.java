package es.uclm.rental_platform.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import es.uclm.rental_platform.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.uclm.rental_platform.service.PropertyService;
import es.uclm.rental_platform.service.UserService;

@Controller
public class HomeController {

    private final PropertyService propertyService;
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public HomeController(
            PropertyService propertyService,
            UserService userService,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.propertyService = propertyService;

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
    public String register(
            @RequestParam(name = "next", required = false) String next,
            @RequestParam(name = "favoritePropertyId", required = false) Long favoritePropertyId,
            Model model) {
        model.addAttribute("next", safeNext(next));
        model.addAttribute("favoritePropertyId", favoritePropertyId);
        return "Register";
    }

    @PostMapping("/Register")
    public String register(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            @RequestParam("profile") String profile,
            @RequestParam(name = "next", required = false) String next,
            @RequestParam(name = "favoritePropertyId", required = false) Long favoritePropertyId,
            HttpServletRequest request,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes) {
        try {
            userService.registrar(email, password, name, confirmPassword, profile);
            if (favoritePropertyId != null) {
                userService.agregarAListaDeseos(email, favoritePropertyId);
            }

            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, password));
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            if (request.getSession(false) != null) {
                request.changeSessionId();
            }

            securityContextRepository.saveContext(context, request, response);

            return "redirect:" + (favoritePropertyId != null ? "/listaDeseos" : safeNext(next));
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("registrationError", exception.getMessage());
            redirectAttributes.addAttribute("next", safeNext(next));
            if (favoritePropertyId != null) {
                redirectAttributes.addAttribute("favoritePropertyId", favoritePropertyId);
            }
            return "redirect:/Register";
        }
    }

    private String safeNext(String next) {
        return "/listaDeseos".equals(next) ? "/listaDeseos" : "/";
    }

    @GetMapping("/Formulary")
    public String formulary() {
        return "Formulary";
    }

    @GetMapping("/listaDeseos")
    public String listaDeseos(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/Register?next=/listaDeseos";
        }

        model.addAttribute("properties", userService.obtenerListaDeseos(userDetails.getUsername()));
        return "listaDeseos";
    }
}
