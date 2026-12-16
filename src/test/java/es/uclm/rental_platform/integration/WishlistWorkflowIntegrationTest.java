package es.uclm.rental_platform.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Photos;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;
import es.uclm.rental_platform.service.UserService;

/** Integración de la wishlist con H2, Spring Security, controladores y vistas Thymeleaf. */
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
    void shouldPersistWishlistInJoinTableAndKeepUsersIsolatedWhenRemovingFavorite() {
        User firstUser = saveRenter("first@example.com", "first-secret");
        User secondUser = saveRenter("second@example.com", "second-secret");
        Property sharedProperty = saveProperty("Avenida Central 10");

        firstUser.getWishlistProperties().add(sharedProperty);
        secondUser.getWishlistProperties().add(sharedProperty);
        userRepository.saveAndFlush(firstUser);
        userRepository.saveAndFlush(secondUser);
        entityManager.clear();

        User reloadedFirst = userRepository.findByIdWithWishlist(firstUser.getId()).orElseThrow();
        User reloadedSecond = userRepository.findByEmailWithWishlist("second@example.com").orElseThrow();
        assertEquals(1, reloadedFirst.getWishlistProperties().size());
        assertEquals(1, reloadedSecond.getWishlistProperties().size());

        reloadedFirst.getWishlistProperties().clear();
        userRepository.saveAndFlush(reloadedFirst);
        entityManager.clear();

        assertTrue(userRepository.findByIdWithWishlist(firstUser.getId()).orElseThrow()
                .getWishlistProperties().isEmpty());
        assertEquals(1, userRepository.findByEmailWithWishlist("second@example.com").orElseThrow()
                .getWishlistProperties().size());
        assertTrue(propertyRepository.existsById(sharedProperty.getId()));
    }

    @Test
    void shouldRedirectGuestToRegistrationAndKeepRegistrationReturnPathSafe() throws Exception {
        Property property = saveProperty("Calle Invitados 1");

        mockMvc.perform(get("/listaDeseos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/Register?next=/listaDeseos"));

        mockMvc.perform(get("/properties"))
                .andExpect(status().isOk())
                .andExpect(view().name("properties"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("favoritePropertyId=" + property.getId())));

        mockMvc.perform(get("/Register").param("next", "https://example.invalid"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("next", "/"));
    }

    @Test
    void shouldRejectGuestFavoritePostsWithoutCsrfAndRequireLoginWithValidCsrf() throws Exception {
        Property property = saveProperty("Calle Segura 2");
        CsrfForm csrf = loadCsrfForm("/Register");

        mockMvc.perform(post("/properties/{id}/wishlist", property.getId())
                        .session(csrf.session()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/properties/{id}/wishlist", property.getId())
                        .session(csrf.session())
                        .param("_csrf", csrf.token()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void shouldRegisterLogInAndSavePropertySelectedBeforeRegistration() throws Exception {
        Property property = saveProperty("Calle Favorita 3");
        CsrfForm form = loadCsrfForm("/Register?next=/listaDeseos&favoritePropertyId=" + property.getId());

        MvcResult registration = mockMvc.perform(post("/Register")
                        .session(form.session())
                        .param("_csrf", form.token())
                        .param("name", "Ana")
                        .param("email", "new-renter@example.com")
                        .param("password", "secure-password")
                        .param("confirmPassword", "secure-password")
                        .param("profile", "renter")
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
                .andExpect(model().attribute("properties", org.hamcrest.Matchers.hasItem(
                        org.hamcrest.Matchers.hasProperty("address", org.hamcrest.Matchers.is("Calle Favorita 3")))));

        User registered = userRepository.findByEmailWithWishlist("new-renter@example.com").orElseThrow();
        assertTrue(registered.isRenter());
        assertTrue(passwordEncoder.matches("secure-password", registered.getPass()));
    }

    @Test
    void shouldAuthenticateWithLoginFormForBcryptAndLegacyPasswords() throws Exception {
        User hashedUser = saveRenter("bcrypt@example.com", "bcrypt-secret");
        User legacyUser = new User("legacy@example.com", "legacy-secret", "Legacy");
        legacyUser.becomeRenter();
        userRepository.saveAndFlush(legacyUser);

        MvcResult loginPage = mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("name=\"username\"")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("name=\"password\"")))
                .andReturn();
        CsrfForm loginForm = csrfFormFrom(loginPage);

        MvcResult bcryptLogin = mockMvc.perform(post("/login")
                        .session(loginForm.session())
                        .param("_csrf", loginForm.token())
                        .param("username", "bcrypt@example.com")
                        .param("password", "bcrypt-secret"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        mockMvc.perform(get("/listaDeseos").session(sessionFrom(bcryptLogin)))
                .andExpect(status().isOk())
                .andExpect(view().name("listaDeseos"));

        CsrfForm legacyForm = loadCsrfForm("/login");
        MvcResult legacyLogin = mockMvc.perform(post("/login")
                        .session(legacyForm.session())
                        .param("_csrf", legacyForm.token())
                        .param("username", "legacy@example.com")
                        .param("password", "legacy-secret"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        mockMvc.perform(get("/listaDeseos").session(sessionFrom(legacyLogin)))
                .andExpect(status().isOk())
                .andExpect(view().name("listaDeseos"));

        assertTrue(hashedUser.isRenter());
    }

    @Test
    void shouldRenderWishlistEmptyAndThenShowPropertyDetailsAndPhoto() throws Exception {
        saveRenter("wishlist-view@example.com", "view-secret");
        MockHttpSession session = login("wishlist-view@example.com", "view-secret");

        mockMvc.perform(get("/listaDeseos").session(session))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("Todavía no has guardado propiedades")));

        Property property = new Property(null, "Calle con Foto 4", "flat", 91.0, 72);
        property.getPhotos().add(new Photos("/uploads/wishlist-test.jpg", property));
        propertyRepository.saveAndFlush(property);
        userService.agregarAListaDeseos("wishlist-view@example.com", property.getId());

        mockMvc.perform(get("/listaDeseos").session(session))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("Calle con Foto 4")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("/uploads/wishlist-test.jpg")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("91.0")));
    }

    @Test
    void shouldRenderFavoriteStarAndToggleItThroughAuthenticatedHttpRequests() throws Exception {
        saveRenter("stars@example.com", "stars-secret");
        MockHttpSession session = login("stars@example.com", "stars-secret");
        Property property = saveProperty("Calle de las Estrellas 5");

        MvcResult unmarkedPage = mockMvc.perform(get("/properties").session(session))
                .andExpect(status().isOk())
                .andReturn();
        assertTrue(unmarkedPage.getResponse().getContentAsString()
                .contains("/properties/" + property.getId() + "/wishlist\""));
        CsrfForm addForm = csrfFormFrom(unmarkedPage);

        mockMvc.perform(post("/properties/{id}/wishlist", property.getId())
                        .session(session)
                        .param("_csrf", addForm.token()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/properties"));

        MvcResult markedPage = mockMvc.perform(get("/properties").session(session))
                .andExpect(status().isOk())
                .andReturn();
        assertTrue(markedPage.getResponse().getContentAsString()
                .contains("/properties/" + property.getId() + "/wishlist/remove"));
        CsrfForm removeForm = csrfFormFrom(markedPage);

        mockMvc.perform(post("/properties/{id}/wishlist/remove", property.getId())
                        .session(session)
                        .param("_csrf", removeForm.token()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/properties"));

        MvcResult unmarkedAgain = mockMvc.perform(get("/properties").session(session))
                .andExpect(status().isOk())
                .andReturn();
        assertTrue(unmarkedAgain.getResponse().getContentAsString()
                .contains("/properties/" + property.getId() + "/wishlist\""));
        assertFalse(unmarkedAgain.getResponse().getContentAsString()
                .contains("/properties/" + property.getId() + "/wishlist/remove"));
    }

    private User saveRenter(String email, String rawPassword) {
        return userService.registrar(email, rawPassword, "Test User", rawPassword, "renter");
    }

    private Property saveProperty(String address) {
        return propertyRepository.saveAndFlush(new Property(null, address, "flat", 75.0, 80));
    }

    private MockHttpSession login(String email, String password) throws Exception {
        CsrfForm form = loadCsrfForm("/login");
        MvcResult result = mockMvc.perform(post("/login")
                        .session(form.session())
                        .param("_csrf", form.token())
                        .param("username", email)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        return sessionFrom(result);
    }

    private CsrfForm loadCsrfForm(String path) throws Exception {
        return csrfFormFrom(mockMvc.perform(get(path)).andExpect(status().isOk()).andReturn());
    }

    private CsrfForm csrfFormFrom(MvcResult result) throws Exception {
        Matcher matcher = CSRF_FIELD.matcher(result.getResponse().getContentAsString());
        if (!matcher.find()) {
            throw new AssertionError("No se encontró el campo CSRF en el formulario renderizado");
        }
        return new CsrfForm((MockHttpSession) result.getRequest().getSession(false), matcher.group(1));
    }

    private MockHttpSession sessionFrom(MvcResult result) {
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private record CsrfForm(MockHttpSession session, String token) {
    }
}
