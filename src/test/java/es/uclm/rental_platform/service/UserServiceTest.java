package es.uclm.rental_platform.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;

import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;

/** Pruebas unitarias del registro y de la asignación de perfiles en el servicio. */
class UserServiceTest {

    private UserRepository userRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        // El repositorio simulado permite probar las decisiones del servicio sin usar H2.
        userRepository = mock(UserRepository.class);
        userService = new UserService(userRepository, mock(PropertyRepository.class));

        // Se devuelve la misma entidad que recibe save, como haría el repositorio en este caso.
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldCreateUserWithOwnerProfile() {
        // Arrange: el correo está libre; solo se solicita el perfil de propietario.
        when(userRepository.existsByEmail("ana@example.com")).thenReturn(false);

        // Act: se registra el usuario con el perfil seleccionado.
        User createdUser = userService.crear("ana@example.com", "clave", "Ana", true, false);

        // Assert: el usuario conserva ese perfil y se persiste una vez.
        assertEquals("ana@example.com", createdUser.getEmail());
        assertTrue(createdUser.isOwner());
        assertFalse(createdUser.isRenter());
        verify(userRepository).save(createdUser);
    }

    @Test
    void shouldCreateUserWithRenterProfile() {
        // Arrange: el correo está libre y se solicita el perfil de inquilino.
        when(userRepository.existsByEmail("ana@example.com")).thenReturn(false);

        // Act
        User createdUser = userService.crear("ana@example.com", "clave", "Ana", false, true);

        // Assert: no se asigna también el perfil de propietario.
        assertFalse(createdUser.isOwner());
        assertTrue(createdUser.isRenter());
        verify(userRepository).save(createdUser);
    }

    @Test
    void shouldCreateUserWithBothProfiles() {
        // Arrange: el correo está libre y se solicitan ambos perfiles.
        when(userRepository.existsByEmail("ana@example.com")).thenReturn(false);

        // Act
        User createdUser = userService.crear("ana@example.com", "clave", "Ana", true, true);

        // Assert: ambos perfiles quedan asociados antes de guardar.
        assertTrue(createdUser.isOwner());
        assertTrue(createdUser.isRenter());
        verify(userRepository).save(createdUser);
    }

    @Test
    void shouldRejectUserWithoutProfilesBeforeAccessingRepository() {
        // Sin perfiles seleccionados, el servicio debe rechazar el alta antes de consultar el repositorio.
        assertThrows(IllegalArgumentException.class,
                () -> userService.crear("ana@example.com", "clave", "Ana", false, false));

        verify(userRepository, never()).existsByEmail(any(String.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectEmailAlreadyInUseWithoutSavingUser() {
        // Arrange: el repositorio confirma que el email ya está registrado.
        when(userRepository.existsByEmail("ana@example.com")).thenReturn(true);

        // Act y assert: se informa del duplicado y no se intenta guardar otra cuenta.
        assertThrows(IllegalArgumentException.class,
                () -> userService.crear("ana@example.com", "clave", "Ana", false, true));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldPropagateRepositoryFailureInsteadOfReturningCreatedUser() {
        // Arrange: el email está libre, pero la persistencia falla al guardar.
        when(userRepository.existsByEmail("ana@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenThrow(new DataAccessResourceFailureException("Fallo de persistencia"));

        // El fallo del backend debe propagarse; el servicio no debe devolver un alta ficticia.
        assertThrows(DataAccessResourceFailureException.class,
                () -> userService.crear("ana@example.com", "clave", "Ana", false, true));

        verify(userRepository).save(any(User.class));
    }
}
