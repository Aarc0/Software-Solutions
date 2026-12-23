package es.uclm.rental_platform.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;

/** Registro de usuarios: perfiles, email único y contraseña cifrada. */
class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserService service;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        service = new UserService(userRepository, mock(PropertyRepository.class), passwordEncoder);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void registrarUsuarioNuevoGuardaLaContrasenaCifradaYLoHaceInquilino() {
        User creado = service.crear("nuevo@test.com", "secreta", "Nuevo");

        assertEquals("nuevo@test.com", creado.getEmail());
        assertNotEquals("secreta", creado.getPass());
        assertTrue(passwordEncoder.matches("secreta", creado.getPass()));
        assertTrue(creado.isRenter());
        verify(userRepository).save(creado);
    }

    @Test
    void shouldCreateUserWithOwnerProfile() {
        User createdUser = service.crear("ana@example.com", "clave", "Ana", true, false);

        assertTrue(createdUser.isOwner());
        assertFalse(createdUser.isRenter());
        assertTrue(passwordEncoder.matches("clave", createdUser.getPass()));
        verify(userRepository).save(createdUser);
    }

    @Test
    void shouldCreateUserWithRenterProfile() {
        User createdUser = service.crear("ana@example.com", "clave", "Ana", false, true);

        assertFalse(createdUser.isOwner());
        assertTrue(createdUser.isRenter());
        verify(userRepository).save(createdUser);
    }

    @Test
    void shouldCreateUserWithBothProfiles() {
        User createdUser = service.crear("ana@example.com", "clave", "Ana", true, true);

        assertTrue(createdUser.isOwner());
        assertTrue(createdUser.isRenter());
        verify(userRepository).save(createdUser);
    }

    @Test
    void shouldRejectRegistrationWithoutAProfileBeforeCheckingEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> service.crear("ana@example.com", "clave", "Ana", false, false));

        verify(userRepository, never()).existsByEmail("ana@example.com");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldAcceptAnyNonBlankEmailValue() {
        User createdUser = service.crear("valor sin formato", "clave", "Ana", false, true);

        assertEquals("valor sin formato", createdUser.getEmail());
        verify(userRepository).existsByEmail("valor sin formato");
        verify(userRepository).save(createdUser);
    }

    @Test
    void shouldRejectBlankEmailWithoutCheckingForDuplicates() {
        assertThrows(IllegalArgumentException.class,
                () -> service.crear("   ", "clave", "Ana", false, true));

        verify(userRepository, never()).existsByEmail("   ");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registrarUnEmailYaRegistradoSeRechazaYNoSeGuarda() {
        when(userRepository.existsByEmail("repetido@test.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.crear("repetido@test.com", "secreta", "Otro"));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldPropagateRepositoryFailureInsteadOfReturningCreatedUser() {
        when(userRepository.existsByEmail("ana@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenThrow(new DataAccessResourceFailureException("Fallo de persistencia"));

        assertThrows(DataAccessResourceFailureException.class,
                () -> service.crear("ana@example.com", "clave", "Ana"));

        verify(userRepository).save(any(User.class));
    }
}
