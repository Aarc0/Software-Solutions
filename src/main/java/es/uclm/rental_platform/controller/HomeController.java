package es.uclm.rental_platform.controller;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.uclm.rental_platform.domain.PropertySearchCriteria;
import es.uclm.rental_platform.service.PropertyService;
import es.uclm.rental_platform.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class HomeController {

    private static final String PROPERTY_MODEL_ATTRIBUTE = "properties";
    private static final String WISHLIST_PATH = "/listaDeseos";
    private static final String REGISTER_VIEW = "Register";
    private static final String ERROR_ATTRIBUTE = "error";

    private final PropertyService propertyService;
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    @ModelAttribute("authenticated")
    public boolean authenticated(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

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
    public String home(@RequestParam(name = "roleError", required = false) String roleError, Model model) {
        model.addAttribute(PROPERTY_MODEL_ATTRIBUTE, propertyService.findAll());
        if ("reservation".equals(roleError)) {
            model.addAttribute("errorMessage", "No puedes reservar con un perfil de propietario. Accede con un perfil de inquilino.");
        } else if ("publish".equals(roleError)) {
            model.addAttribute("errorMessage", "No puedes publicar con un perfil de inquilino. Accede con un perfil de propietario.");
        }
        return "home";
    }

    public String home(Model model) {
        return home(null, model);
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
        return REGISTER_VIEW;
    }

    @PostMapping("/Register")
    public String register(@RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam(required = false) List<String> roles,
            @RequestParam(name = "next", required = false) String next,
            @RequestParam(name = "favoritePropertyId", required = false) Long favoritePropertyId,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) {
        model.addAttribute("next", safeNext(next));
        model.addAttribute("favoritePropertyId", favoritePropertyId);

        if (!hasRequiredRegistrationFields(username, email, password, confirmPassword)) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return REGISTER_VIEW;
        }
        if (!passwordsMatch(password, confirmPassword)) {
            model.addAttribute(ERROR_ATTRIBUTE, "Las contraseñas no coinciden.");
            return REGISTER_VIEW;
        }
        if (!hasValidRoles(roles)) {
            model.addAttribute(ERROR_ATTRIBUTE, "Selecciona al menos un perfil válido.");
            return REGISTER_VIEW;
        }

        boolean owner = roles.contains("OWNER");
        boolean renter = roles.contains("RENTER");
        boolean continueToWishlist = WISHLIST_PATH.equals(safeNext(next));
        try {
            if (favoritePropertyId == null) {
                userService.crear(email, password, username, owner, renter);
                if (!continueToWishlist) {
                    return "redirect:/";
                }
            } else {
                userService.crearConFavorito(email, password, username, favoritePropertyId, owner, renter);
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
            return "redirect:" + WISHLIST_PATH;
        } catch (IllegalArgumentException exception) {
            model.addAttribute(ERROR_ATTRIBUTE, exception.getMessage());
            return REGISTER_VIEW;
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

    private boolean hasRequiredRegistrationFields(String username, String email, String password,
            String confirmPassword) {
        return !username.isBlank() && !email.isBlank() && !password.isBlank() && !confirmPassword.isBlank();
    }

    private boolean passwordsMatch(String password, String confirmPassword) {
        return password.equals(confirmPassword);
    }

    private boolean hasValidRoles(List<String> roles) {
        return roles != null && !roles.isEmpty()
                && roles.stream().allMatch(role -> "OWNER".equals(role) || "RENTER".equals(role));
    }

    @GetMapping("/List")
    public String List(@ModelAttribute("filters") PropertySearchCriteria filters, Model model,
            Authentication authentication){
        boolean authenticated = authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
        // Solo un inquilino puede añadir favoritos; un invitado es dirigido al registro (que crea un inquilino).
        boolean renter = authenticated && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_RENTER".equals(authority.getAuthority()));
        model.addAttribute("authenticated", authenticated);
        model.addAttribute("canWishlist", renter);
        model.addAttribute("wishlistIds", renter
                ? userService.obtenerIdsListaDeseos(authentication.getName())
                : Set.of());
        try {
            model.addAttribute(PROPERTY_MODEL_ATTRIBUTE, propertyService.search(filters));
        } catch (IllegalArgumentException exception) {
            model.addAttribute(PROPERTY_MODEL_ATTRIBUTE, List.of());
            model.addAttribute("errorMessage", exception.getMessage());
        }
        return "List";
    }
    
}
