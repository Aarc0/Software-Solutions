package es.uclm.rental_platform.controller;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.service.PropertyService;
import es.uclm.rental_platform.service.UserService;

@Controller 
public class PropertyController {

    private static final String PROPERTY_LIST_REDIRECT = "redirect:/List";

    //Objeto a utilizar para ayudar a llevar una traza de la comunicacion. Aparecera en la terminal
    private static final Logger logger =LoggerFactory.getLogger(PropertyController.class);

    //Creacion del service
    private final PropertyService propertyService;
    private final UserService userService;

    @Autowired
    public PropertyController(PropertyService propertyService, UserService userService) {
        this.propertyService = propertyService;
        this.userService = userService;
    }

    /** Retained for existing controller callers that only publish properties. */
    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
        this.userService = null;
    }

    @GetMapping("/publish")
    public String formulary(Model model){
        model.addAttribute("property", new Property(null, null, null, null, null));

        logger.info("GET /publish recibido correctamente");
        return "Formulary";
    }

    @GetMapping("/property/{id}")
    public String propertyDetails(@PathVariable Long id, Model model){
        Optional<Property> property = propertyService.findById(id);
        if (property.isEmpty()) {
            return PROPERTY_LIST_REDIRECT;
        }

        model.addAttribute("property", property.get());
        return "PropertyDetail";
    }

    @PostMapping("/publish") //Cuando se de a publicar inmueble se haga el post. Usar service para enviar datos a dom
    // Authentication contiene la identidad de la sesión; getName() devuelve el email autenticado.
    public String publishProperty(@ModelAttribute Property property, // Añadidas las etiquetas para poder solicitar bien las fotos
        BindingResult bindingResult,
        @RequestParam(name = "fotos", required = false) List<MultipartFile> fotos,
        Model model, Principal principal){
        if (principal == null) {
            return "redirect:/login";
        }
        java.util.Map<String, String> fieldErrors = new java.util.LinkedHashMap<>();
        if (property.getType() == null || property.getType().isBlank()) fieldErrors.put("type", "Selecciona un tipo de inmueble.");
        if (property.getCity() == null || property.getCity().isBlank()) fieldErrors.put("city", "La ciudad es obligatoria.");
        if (property.getStreet() == null || property.getStreet().isBlank()) fieldErrors.put("street", "La calle es obligatoria.");
        if (property.getNightPrice() == null || property.getNightPrice() < 0) fieldErrors.put("nightPrice", "Introduce un precio válido (0 o superior).");
        if (property.getSurface() == null || property.getSurface() <= 0) fieldErrors.put("surface", "La superficie debe ser mayor que 0.");
        if (bindingResult.hasErrors()) {
            bindingResult.getFieldErrors().forEach(error -> fieldErrors.put(error.getField(), "Introduce un valor válido."));
        }
        if (!fieldErrors.isEmpty()) {
            model.addAttribute("fieldErrors", fieldErrors);
            model.addAttribute("errorMessage", "Revisa los campos marcados antes de publicar.");
            return "Formulary";
        }
        try {
            this.propertyService.crear(property, fotos, principal.getName());
        } catch (IllegalArgumentException exception) {
            model.addAttribute("fieldErrors", java.util.Map.of());
            model.addAttribute("errorMessage", exception.getMessage());
            return "Formulary";
        }
        logger.info("POST /publish recibido correctamente");
        return "redirect:/"; //Redirige al home.html
    }

    @PostMapping("/properties/{id}/wishlist")
    public String addToWishlist(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        userService.agregarAListaDeseos(userDetails.getUsername(), id);
        return PROPERTY_LIST_REDIRECT;
    }

    @PostMapping("/properties/{id}/wishlist/remove")
    public String removeFromWishlist(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        userService.quitarDeListaDeseos(userDetails.getUsername(), id);
        return PROPERTY_LIST_REDIRECT;
    }

    //Adicion de exceptionHandler para controlar errores. Muy general

    @ExceptionHandler(Exception.class)
    public String handleError(Exception e){
        logger.error("Se ha producido un error ", e);

        return "error"; //html que aparece cuando se produc un error

    }
}
