package es.uclm.rental_platform.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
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
import es.uclm.rental_platform.config.SecurityConfig;

class UserWishlistServiceTest {

    private static final Long USER_ID = 17L;
    private static final Long PROPERTY_ID = 42L;
    private static final String EMAIL = "ana@example.com";

    private UserRepository userRepository;
    private PropertyRepository propertyRepository;
    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        propertyRepository = mock(PropertyRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        userService = new UserService(userRepository, propertyRepository, passwordEncoder);
    }

    @Test
    void shouldReturnOnlyTheWishlistOfRequestedUser() {
        User user = userWithId(USER_ID);
        Property favorite = propertyWithId(PROPERTY_ID);
        user.getWishlistProperties().add(favorite);
        when(userRepository.findByIdWithWishlist(USER_ID)).thenReturn(Optional.of(user));

        Set<Property> result = userService.obtenerListaDeseos(USER_ID);

        assertEquals(Set.of(favorite), result);
    }

    @Test
    void shouldReturnWishlistByAuthenticatedUsersEmailAndInitializePhotos() {
        User user = userWithId(USER_ID);
        Property favorite = new Property(null, "Calle Mayor 1", "flat", 80.0, 65);
        user.getWishlistProperties().add(favorite);
        when(userRepository.findByEmailWithWishlist(EMAIL)).thenReturn(Optional.of(user));

        List<Property> result = userService.obtenerListaDeseos(EMAIL);

        assertEquals(List.of(favorite), result);
        assertTrue(favorite.getPhotos().isEmpty());
    }

    @Test
    void shouldAddPropertyToWishlistAndPersistUser() {
        User user = userWithId(USER_ID);
        Property property = propertyWithId(PROPERTY_ID);
        when(userRepository.findByEmailWithWishlist(EMAIL)).thenReturn(Optional.of(user));
        when(propertyRepository.findById(PROPERTY_ID)).thenReturn(Optional.of(property));
        when(userRepository.save(user)).thenReturn(user);

        userService.agregarAListaDeseos(EMAIL, PROPERTY_ID);

        assertTrue(user.getWishlistProperties().contains(property));
        verify(userRepository).save(user);
    }

    @Test
    void shouldNotAddSamePropertyTwice() {
        User user = userWithId(USER_ID);
        Property property = propertyWithId(PROPERTY_ID);
        user.getWishlistProperties().add(property);
        when(userRepository.findByEmailWithWishlist(EMAIL)).thenReturn(Optional.of(user));
        when(propertyRepository.findById(PROPERTY_ID)).thenReturn(Optional.of(property));

        userService.agregarAListaDeseos(EMAIL, PROPERTY_ID);

        assertEquals(1, user.getWishlistProperties().size());
        verify(userRepository).save(user);
    }

    @Test
    void shouldRemovePropertyFromWishlistWithoutDeletingProperty() {
        User user = userWithId(USER_ID);
        Property property = propertyWithId(PROPERTY_ID);
        user.getWishlistProperties().add(property);
        when(userRepository.findByEmailWithWishlist(EMAIL)).thenReturn(Optional.of(user));

        userService.quitarDeListaDeseos(EMAIL, PROPERTY_ID);

        assertFalse(user.getWishlistProperties().contains(property));
        verify(userRepository).save(user);
        verify(propertyRepository, never()).delete(any(Property.class));
        verify(propertyRepository, never()).deleteById(PROPERTY_ID);
    }

    @Test
    void shouldFailWhenAddingFavoriteForUnknownUser() {
        when(userRepository.findByEmailWithWishlist(EMAIL)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> userService.agregarAListaDeseos(EMAIL, PROPERTY_ID));

        verify(propertyRepository, never()).findById(PROPERTY_ID);
    }

    @Test
    void shouldFailWhenAddingUnknownProperty() {
        User user = userWithId(USER_ID);
        when(userRepository.findByEmailWithWishlist(EMAIL)).thenReturn(Optional.of(user));
        when(propertyRepository.findById(PROPERTY_ID)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> userService.agregarAListaDeseos(EMAIL, PROPERTY_ID));

        assertTrue(user.getWishlistProperties().isEmpty());
    }

    @Test
    void shouldRegisterOwnerAndRenterWithEncodedPasswords() {
        PasswordEncoder realPasswordEncoder = new SecurityConfig().passwordEncoder();
        UserService registrationService = new UserService(
                userRepository, propertyRepository, realPasswordEncoder);
        when(userRepository.existsByEmail("renter@example.com")).thenReturn(false);
        when(userRepository.existsByEmail("owner@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User renter = registrationService.registrar(
                "renter@example.com", "renter-secret", "Renter", "renter-secret", "renter");
        User owner = registrationService.registrar(
                "owner@example.com", "owner-secret", "Owner", "owner-secret", "owner");

        assertTrue(renter.isRenter());
        assertFalse(renter.isOwner());
        assertTrue(owner.isOwner());
        assertFalse(owner.isRenter());
        assertTrue(realPasswordEncoder.matches("renter-secret", renter.getPass()));
        assertTrue(realPasswordEncoder.matches("owner-secret", owner.getPass()));
    }

    @Test
    void shouldRejectInvalidRegistrationAndDuplicateEmailWithoutSaving() {
        when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () ->
                userService.registrar("new@example.com", "secret", "Ana", "different", "renter"));
        assertThrows(IllegalArgumentException.class, () ->
                userService.registrar("new@example.com", "secret", "Ana", "secret", "admin"));
        assertThrows(IllegalArgumentException.class, () ->
                userService.registrar("taken@example.com", "secret", "Ana", "secret", "renter"));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldAddAndRemoveFavoriteUsingUserIdOverloads() {
        User user = userWithId(USER_ID);
        Property property = propertyWithId(PROPERTY_ID);
        when(userRepository.findByIdWithWishlist(USER_ID)).thenReturn(Optional.of(user));
        when(propertyRepository.findById(PROPERTY_ID)).thenReturn(Optional.of(property));

        userService.agregarAListaDeseos(USER_ID, PROPERTY_ID);
        assertTrue(user.getWishlistProperties().contains(property));

        userService.quitarDeListaDeseos(USER_ID, PROPERTY_ID);
        assertFalse(user.getWishlistProperties().contains(property));
        verify(userRepository, times(2)).save(user);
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
