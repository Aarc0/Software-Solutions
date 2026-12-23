package es.uclm.rental_platform.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;

class UserWishlistServiceTest {

    private static final Long USER_ID = 17L;
    private static final Long PROPERTY_ID = 42L;
    private static final String EMAIL = "ana@example.com";

    private UserRepository userRepository;
    private PropertyRepository propertyRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        propertyRepository = mock(PropertyRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        userService = new UserService(userRepository, propertyRepository, passwordEncoder);
    }

    @Test
    void shouldReturnOnlyTheWishlistOfRequestedUser() {
        User user = userWithId(USER_ID);
        Property property = propertyWithId(PROPERTY_ID);
        user.getWishlistProperties().add(property);
        when(userRepository.findByIdWithWishlist(USER_ID)).thenReturn(Optional.of(user));

        Set<Property> result = userService.obtenerListaDeseos(USER_ID);

        assertEquals(Set.of(property), result);
    }

    @Test
    void shouldReturnWishlistByEmailAndExposeFavoriteIds() {
        User user = userWithId(USER_ID);
        Property property = propertyWithId(PROPERTY_ID);
        user.getWishlistProperties().add(property);
        when(userRepository.findByEmailWithWishlist(EMAIL)).thenReturn(Optional.of(user));

        assertEquals(List.of(property), userService.obtenerListaDeseos(EMAIL));
        assertEquals(Set.of(PROPERTY_ID), userService.obtenerIdsListaDeseos(EMAIL));
    }

    @Test
    void shouldAddFavoriteAndPersistUser() {
        User user = userWithId(USER_ID);
        Property property = propertyWithId(PROPERTY_ID);
        when(userRepository.findByEmailWithWishlist(EMAIL)).thenReturn(Optional.of(user));
        when(propertyRepository.findById(PROPERTY_ID)).thenReturn(Optional.of(property));

        userService.agregarAListaDeseos(EMAIL, PROPERTY_ID);

        assertTrue(user.getWishlistProperties().contains(property));
        verify(userRepository).save(user);
    }

    @Test
    void shouldNotAddSamePersistedPropertyTwice() {
        User user = userWithId(USER_ID);
        Property existingFavorite = propertyWithId(PROPERTY_ID);
        Property samePersistedProperty = propertyWithId(PROPERTY_ID);
        user.getWishlistProperties().add(existingFavorite);
        when(userRepository.findByEmailWithWishlist(EMAIL)).thenReturn(Optional.of(user));
        when(propertyRepository.findById(PROPERTY_ID)).thenReturn(Optional.of(samePersistedProperty));

        userService.agregarAListaDeseos(EMAIL, PROPERTY_ID);

        assertEquals(1, user.getWishlistProperties().size());
        verify(userRepository).save(user);
    }

    @Test
    void shouldRemoveFavoriteWithoutDeletingProperty() {
        User user = userWithId(USER_ID);
        Property property = propertyWithId(PROPERTY_ID);
        user.getWishlistProperties().add(property);
        when(userRepository.findByEmailWithWishlist(EMAIL)).thenReturn(Optional.of(user));

        userService.quitarDeListaDeseos(EMAIL, PROPERTY_ID);

        assertFalse(user.getWishlistProperties().contains(property));
        verify(userRepository).save(user);
        verify(propertyRepository, never()).delete(property);
        verify(propertyRepository, never()).deleteById(PROPERTY_ID);
    }

    @Test
    void shouldRejectFavoriteForUnknownUserWithoutLookingUpProperty() {
        when(userRepository.findByEmailWithWishlist(EMAIL)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> userService.agregarAListaDeseos(EMAIL, PROPERTY_ID));

        verifyNoInteractions(propertyRepository);
    }

    @Test
    void shouldRejectFavoriteForUnknownPropertyWithoutSavingUser() {
        User user = userWithId(USER_ID);
        when(userRepository.findByEmailWithWishlist(EMAIL)).thenReturn(Optional.of(user));
        when(propertyRepository.findById(PROPERTY_ID)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> userService.agregarAListaDeseos(EMAIL, PROPERTY_ID));

        assertTrue(user.getWishlistProperties().isEmpty());
        verify(userRepository, never()).save(user);
    }

    @Test
    void shouldRejectNullPropertyIdWhenRemovingFavorite() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.quitarDeListaDeseos(EMAIL, null));

        verifyNoInteractions(userRepository, propertyRepository);
    }

    private User userWithId(Long id) {
        User user = new User(EMAIL, "encoded", "Ana");
        user.setId(id);
        return user;
    }

    private Property propertyWithId(Long id) {
        Property property = mock(Property.class);
        when(property.getId()).thenReturn(id);
        return property;
    }
}
