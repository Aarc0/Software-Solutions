package es.uclm.rental_platform.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.service.PropertyService;
import es.uclm.rental_platform.service.UserService;

class HomeControllerWishlistTest {

    private UserService userService;
    private PropertyService propertyService;
    private AuthenticationManager authenticationManager;
    private SecurityContextRepository securityContextRepository;
    private HomeController controller;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        propertyService = mock(PropertyService.class);
        authenticationManager = mock(AuthenticationManager.class);
        securityContextRepository = mock(SecurityContextRepository.class);
        controller = new HomeController(
                propertyService, userService, authenticationManager, securityContextRepository);
    }

    @Test
    void shouldSendAnonymousVisitorToRegistrationBeforeShowingWishlist() {
        String result = controller.listaDeseos(new ExtendedModelMap(), null);

        assertEquals("redirect:/Register?next=/listaDeseos", result);
        verifyNoInteractions(userService);
    }

    @Test
    void shouldLoadWishlistForAuthenticatedUser() {
        UserDetails user = User.withUsername("ana@example.com")
                .password("ignored")
                .authorities("ROLE_RENTER")
                .build();
        List<Property> properties = List.of(new Property(null, "Calle Mayor 1", "flat", 80.0, 65));
        ExtendedModelMap model = new ExtendedModelMap();
        when(userService.obtenerListaDeseos("ana@example.com")).thenReturn(properties);

        String view = controller.listaDeseos(model, user);

        assertEquals("listaDeseos", view);
        assertEquals(properties, model.get("properties"));
        verify(userService).obtenerListaDeseos("ana@example.com");
    }

    @Test
    void shouldCreateAccountSaveSelectedFavoriteAndStartSession() {
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        RedirectAttributesModelMap redirectAttributes = new RedirectAttributesModelMap();

        String result = controller.register(
                "Ana", "ana@example.com", "secret", "secret", "renter",
                "/listaDeseos", 42L, request, response, redirectAttributes);

        assertEquals("redirect:/listaDeseos", result);
        verify(userService).registrar("ana@example.com", "secret", "Ana", "secret", "renter");
        verify(userService).agregarAListaDeseos("ana@example.com", 42L);
        verify(authenticationManager).authenticate(any(Authentication.class));
        verify(securityContextRepository).saveContext(any(), same(request), same(response));
    }
}
