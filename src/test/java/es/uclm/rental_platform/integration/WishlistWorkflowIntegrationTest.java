package es.uclm.rental_platform.integration;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Photos;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;
import es.uclm.rental_platform.service.UserService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/** End-to-end checks for wishlist persistence, navigation, registration and request security. */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:wishlist_workflow;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
@Transactional
class WishlistWorkflowIntegrationTest {

    private static final Pattern CSRF_FIELD = Pattern.compile(
            "<input(?=[^>]*name=\"_csrf\")(?=[^>]*value=\"([^\"]+)\")[^>]*>");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldPersistFavoritesSeparatelyAndKeepPropertyAfterRemovingOneFavorite() {
        User firstUser = userService.crear("first@example.com", "first-secret", "First");
        User secondUser = userService.crear("second@example.com", "second-secret", "Second");
        Property sharedProperty = saveProperty("Avenida Central 10");

        userService.agregarAListaDeseos(firstUser.getId(), sharedProperty.getId());
        userService.agregarAListaDeseos(secondUser.getId(), sharedProperty.getId());
        entityManager.flush();
        entityManager.clear();

        User reloadedFirst = userRepository.findByIdWithWishlist(firstUser.getId()).orElseThrow();
        User reloadedSecond = userRepository.findByEmailWithWishlist("second@example.com").orElseThrow();
        assertEquals(1, reloadedFirst.getWishlistProperties().size());
        assertEquals(1, reloadedSecond.getWishlistProperties().size());

        userService.quitarDeListaDeseos(firstUser.getId(), sharedProperty.getId());
        entityManager.flush();
        entityManager.clear();

        assertTrue(userRepository.findByIdWithWishlist(firstUser.getId()).orElseThrow()
                .getWishlistProperties().isEmpty());
        assertEquals(1, userRepository.findByEmailWithWishlist("second@example.com").orElseThrow()
                .getWishlistProperties().size());
        assertTrue(propertyRepository.existsById(sharedProperty.getId()));
    }

    @Test
    void shouldRegisterLogInAndSaveThePropertySelectedByGuest() throws Exception {
        Property property = saveProperty("Calle Favorita 3");
        CsrfForm registrationForm = loadCsrfForm("/Register?next=/listaDeseos&favoritePropertyId=" + property.getId());

        MvcResult registration = mockMvc.perform(post("/Register")
                        .session(registrationForm.session())
                        .param("_csrf", registrationForm.token())
                        .param("username", "Ana")
                        .param("email", "new-renter@example.com")
                        .param("password", "secure-password")
                        .param("confirmPassword", "secure-password")
                        .param("roles", "RENTER")
                        .param("next", "/listaDeseos")
                        .param("favoritePropertyId", property.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/listaDeseos"))
                .andReturn();

        MockHttpSession authenticatedSession = sessionFrom(registration);
        assertNotNull(authenticatedSession);
        mockMvc.perform(get("/listaDeseos").session(authenticatedSession))
                .andExpect(status().isOk())
                .andExpect(view().name("listaDeseos"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Calle Favorita 3")));

        User registeredUser = userRepository.findByEmailWithWishlist("new-renter@example.com").orElseThrow();
        assertTrue(registeredUser.isRenter());
        assertTrue(passwordEncoder.matches("secure-password", registeredUser.getPass()));
        assertEquals(1, registeredUser.getWishlistProperties().size());
    }

    @Test
    void shouldShowFavoriteControlsAndRemoveFavoriteFromTheRenderedPages() throws Exception {
        Property property = saveProperty("Calle de las Estrellas 5");
        property.getPhotos().add(new Photos("/uploads/wishlist-test.jpg", property));
        propertyRepository.saveAndFlush(property);
        MockHttpSession authenticatedSession = registerWithFavorite(property);

        MvcResult markedPage = mockMvc.perform(get("/List").session(authenticatedSession))
                .andExpect(status().isOk())
                .andExpect(view().name("List"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("wishlist/remove")))
                .andReturn();
        CsrfForm removeForm = csrfFormFrom(markedPage);

        mockMvc.perform(post("/properties/{id}/wishlist/remove", property.getId())
                        .session(authenticatedSession)
                        .param("_csrf", removeForm.token()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/List"));

        mockMvc.perform(get("/listaDeseos").session(authenticatedSession))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Todavía no has guardado propiedades")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("href=\"/List\"")));

        assertFalse(userService.obtenerListaDeseos("wishlist-user@example.com").stream()
                .anyMatch(savedProperty -> savedProperty.getId().equals(property.getId())));

        MvcResult unmarkedPage = mockMvc.perform(get("/List").session(authenticatedSession))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("wishlist-test.jpg")))
                .andReturn();
        CsrfForm addForm = csrfFormFrom(unmarkedPage);
        mockMvc.perform(post("/properties/{id}/wishlist", property.getId())
                        .session(authenticatedSession)
                        .param("_csrf", addForm.token()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/List"));

        mockMvc.perform(get("/listaDeseos").session(authenticatedSession))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Calle de las Estrellas 5")));
    }

    @Test
    void shouldRequireLoginAndCsrfForWishlistActions() throws Exception {
        Property property = saveProperty("Calle Segura 2");
        mockMvc.perform(get("/listaDeseos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/Register?next=/listaDeseos"));

        CsrfForm form = loadCsrfForm("/Register");
        mockMvc.perform(post("/properties/{id}/wishlist", property.getId())
                        .session(form.session()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/properties/{id}/wishlist", property.getId())
                        .session(form.session())
                        .param("_csrf", form.token()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void shouldSendGuestWishlistAccessThroughRegistrationAndReturnAfterSignup() throws Exception {
        mockMvc.perform(get("/listaDeseos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/Register?next=/listaDeseos"));

        CsrfForm registrationForm = loadCsrfForm("/Register?next=/listaDeseos");
        MvcResult registration = mockMvc.perform(post("/Register")
                        .session(registrationForm.session())
                        .param("_csrf", registrationForm.token())
                        .param("username", "List Visitor")
                        .param("email", "list-visitor@example.com")
                        .param("password", "list-visitor-secret")
                        .param("confirmPassword", "list-visitor-secret")
                        .param("roles", "RENTER")
                        .param("next", "/listaDeseos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/listaDeseos"))
                .andReturn();

        mockMvc.perform(get("/listaDeseos").session(sessionFrom(registration)))
                .andExpect(status().isOk())
                .andExpect(view().name("listaDeseos"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Todavía no has guardado propiedades")));

        mockMvc.perform(get("/Register").param("next", "https://example.invalid"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"next\" value=\"/\"")));
    }

    @Test
    void shouldLinkGuestStarToRegistrationWithTheSelectedProperty() throws Exception {
        Property property = saveProperty("Calle Registro 8");

        mockMvc.perform(get("/List"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "/Register?next=/listaDeseos&amp;favoritePropertyId=" + property.getId())));
    }

    @Test
    void shouldNotOfferOrAllowFavoritesToUsersWithoutTheRenterRole() throws Exception {
        Property property = saveProperty("Calle Propietario 9");
        User owner = new User("owner-only@example.com", passwordEncoder.encode("owner-secret"), "Owner");
        owner.becomeOwner();
        userRepository.saveAndFlush(owner);

        CsrfForm form = loadCsrfForm("/Register");
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "owner-only@example.com", null, List.of(new SimpleGrantedAuthority("ROLE_OWNER"))));
        form.session().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

        mockMvc.perform(get("/List").session(form.session()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Calle Propietario 9")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("/wishlist"))))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("favoritePropertyId"))));

        mockMvc.perform(post("/properties/{id}/wishlist", property.getId())
                        .session(form.session())
                        .param("_csrf", form.token()))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnToHomeAfterRegularRegistration() throws Exception {
        CsrfForm form = loadCsrfForm("/Register");

        mockMvc.perform(post("/Register")
                        .session(form.session())
                        .param("_csrf", form.token())
                        .param("username", "Regular User")
                        .param("email", "regular-user@example.com")
                        .param("password", "regular-secret")
                        .param("confirmPassword", "regular-secret")
                        .param("roles", "RENTER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        assertTrue(userRepository.findByEmail("regular-user@example.com").isPresent());
    }

    private MockHttpSession registerWithFavorite(Property property) throws Exception {
        CsrfForm form = loadCsrfForm("/Register?next=/listaDeseos&favoritePropertyId=" + property.getId());
        MvcResult result = mockMvc.perform(post("/Register")
                        .session(form.session())
                        .param("_csrf", form.token())
                        .param("username", "Wishlist User")
                        .param("email", "wishlist-user@example.com")
                        .param("password", "wishlist-secret")
                        .param("confirmPassword", "wishlist-secret")
                        .param("roles", "RENTER")
                        .param("next", "/listaDeseos")
                        .param("favoritePropertyId", property.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/listaDeseos"))
                .andReturn();
        return sessionFrom(result);
    }

    private Property saveProperty(String address) {
        Property property = new Property(null, address, "flat", 75.0, 80);
        property.setCity("Toledo");
        property.setStreet(address);
        return propertyRepository.saveAndFlush(property);
    }

    private CsrfForm loadCsrfForm(String path) throws Exception {
        return csrfFormFrom(mockMvc.perform(get(path)).andExpect(status().isOk()).andReturn());
    }

    private CsrfForm csrfFormFrom(MvcResult result) throws Exception {
        Matcher matcher = CSRF_FIELD.matcher(result.getResponse().getContentAsString());
        if (!matcher.find()) {
            throw new AssertionError("No se encontró el campo CSRF en la página renderizada");
        }
        return new CsrfForm(sessionFrom(result), matcher.group(1));
    }

    private MockHttpSession sessionFrom(MvcResult result) {
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private record CsrfForm(MockHttpSession session, String token) {
    }
}
