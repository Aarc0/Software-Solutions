package es.uclm.rental_platform.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.uclm.rental_platform.domain.PropertySearchCriteria;
import es.uclm.rental_platform.service.PropertyService;
import es.uclm.rental_platform.service.UserService;

@Controller
public class HomeController {

    private static final String PROPERTY_MODEL_ATTRIBUTE = "properties";
    private static final String WISHLIST_PATH = "/listaDeseos";

    private final PropertyService propertyService;
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    @Autowired
    public HomeController(PropertyService propertyService, UserService userService,
            AuthenticationManager authenticationManager, SecurityContextRepository securityContextRepository) {
        this.propertyService = propertyService;
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    /** Retained for callers that only use the original home and registration methods. */
    public HomeController(PropertyService propertyService, UserService userService) {
        this(propertyService, userService, null, null);
    }

    @GetMapping("/")
    public String home(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("properties", propertyService.findAll());
        model.addAttribute("owner", userDetails != null && userDetails.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_OWNER".equals(authority.getAuthority())));
        model.addAttribute("authenticatedEmail", userDetails == null ? null : userDetails.getUsername());
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/Register")
    public String registerPage(@RequestParam(name = "next", required = false) String next,
            @RequestParam(name = "favoritePropertyId", required = false) Long favoritePropertyId,
            Model model) {
        model.addAttribute("next", safeNext(next));
        model.addAttribute("favoritePropertyId", favoritePropertyId);
        return "Register";
    }

    @PostMapping("/Register")
    public String register(@RequestParam String usuarioemail,
            @RequestParam String email,
            @RequestParam String contrasena,
            @RequestParam(name = "next", required = false) String next,
            @RequestParam(name = "favoritePropertyId", required = false) Long favoritePropertyId,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) {
        try {
            String name = (usuarioemail != null && !usuarioemail.isBlank()) ? usuarioemail : "Usuario";
            String safeReturnPath = safeNext(next);
            if (favoritePropertyId == null) {
                userService.crear(email, contrasena, name);
                if (!WISHLIST_PATH.equals(safeReturnPath)) {
                    return "redirect:/login";
                }
            } else {
                userService.crearConFavorito(email, contrasena, name, favoritePropertyId);
            }

            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, contrasena));
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            if (request.getSession(false) != null) {
                request.changeSessionId();
            }
            securityContextRepository.saveContext(context, request, response);
            return "redirect:" + (favoritePropertyId != null ? WISHLIST_PATH : safeReturnPath);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "No se pudo registrar: " + e.getMessage());
            model.addAttribute("next", safeNext(next));
            model.addAttribute("favoritePropertyId", favoritePropertyId);
            return "Register";
        }
    }

    @GetMapping("/Formulary")
    public String formulary() {
        return "Formulary";
    }

    @GetMapping(WISHLIST_PATH)
    public String listaDeseos(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/Register?next=" + WISHLIST_PATH;
        }
        model.addAttribute(PROPERTY_MODEL_ATTRIBUTE, userService.obtenerListaDeseos(userDetails.getUsername()));
        return "listaDeseos";
    }

    private String safeNext(String next) {
        return WISHLIST_PATH.equals(next) ? WISHLIST_PATH : "/";
    }
    @GetMapping("/List")
    public String List(@ModelAttribute("filters") PropertySearchCriteria filters, Model model){
        try {
            model.addAttribute(PROPERTY_MODEL_ATTRIBUTE, propertyService.search(filters));
        } catch (IllegalArgumentException exception) {
            model.addAttribute(PROPERTY_MODEL_ATTRIBUTE, List.of());
            model.addAttribute("errorMessage", exception.getMessage());
        }
        return "List";
    }
    
}
