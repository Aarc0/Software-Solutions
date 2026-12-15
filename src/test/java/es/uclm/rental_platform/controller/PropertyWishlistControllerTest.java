package es.uclm.rental_platform.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.ui.ExtendedModelMap;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.service.PropertyService;
import es.uclm.rental_platform.service.UserService;

class PropertyWishlistControllerTest {

    private PropertyService propertyService;
    private UserService userService;
    private PropertyController controller;

    @BeforeEach
    void setUp() {
        propertyService = mock(PropertyService.class);
        userService = mock(UserService.class);
        controller = new PropertyController(propertyService, userService);
    }

    @Test
    void shouldRenderAllPropertiesAndCurrentUsersFavoriteIds() {
        ExtendedModelMap model = new ExtendedModelMap();
        List<Property> properties = List.of(new Property(null, "Calle Mayor 1", "flat", 80.0, 65));
        UserDetails user = authenticatedUser("ana@example.com");
        when(propertyService.obtenerTodas()).thenReturn(properties);
        when(userService.obtenerIdsListaDeseos("ana@example.com")).thenReturn(Set.of(42L));

        String view = controller.listProperties(model, user);

        assertEquals("properties", view);
        assertEquals(properties, model.get("properties"));
        assertEquals(Set.of(42L), model.get("wishlistIds"));
        assertEquals(true, model.get("authenticated"));
    }

    @Test
    void shouldRenderPropertiesForAnonymousUserWithoutLoadingWishlist() {
        ExtendedModelMap model = new ExtendedModelMap();
        when(propertyService.obtenerTodas()).thenReturn(List.of());

        String view = controller.listProperties(model, null);

        assertEquals("properties", view);
        assertEquals(false, model.get("authenticated"));
        assertEquals(Set.of(), model.get("wishlistIds"));
        verifyNoInteractions(userService);
    }

    @Test
    void shouldAddFavoriteForAuthenticatedUser() {
        UserDetails user = authenticatedUser("ana@example.com");

        String redirect = controller.addToWishlist(42L, user);

        assertEquals("redirect:/properties", redirect);
        verify(userService).agregarAListaDeseos("ana@example.com", 42L);
    }

    @Test
    void shouldRemoveFavoriteForAuthenticatedUser() {
        UserDetails user = authenticatedUser("ana@example.com");

        String redirect = controller.removeFromWishlist(42L, user);

        assertEquals("redirect:/properties", redirect);
        verify(userService).quitarDeListaDeseos("ana@example.com", 42L);
    }

    @Test
    void shouldRedirectAnonymousUserToLoginWithoutChangingWishlist() {
        assertEquals("redirect:/login", controller.addToWishlist(42L, null));
        assertEquals("redirect:/login", controller.removeFromWishlist(42L, null));

        verifyNoInteractions(userService);
    }

    private UserDetails authenticatedUser(String email) {
        return User.withUsername(email)
                .password("ignored")
                .authorities("ROLE_RENTER")
                .build();
    }
}
