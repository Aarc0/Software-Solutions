package es.uclm.rental_platform.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.UserRepository;

/** Comprueba que cada usuario recibe los roles que le corresponden según sus perfiles. */
class CustomUserDetailsServiceTest {

    private UserRepository userRepository;
    private CustomUserDetailsService service;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        service = new CustomUserDetailsService(userRepository);
    }

    private List<String> rolesDe(UserDetails detalles) {
        return detalles.getAuthorities().stream().map(autoridad -> autoridad.getAuthority()).toList();
    }

    @Test
    void usuarioConPerfilDeInquilinoRecibeSoloElRolRenter() {
        User user = new User("miguel@test.com", "hash-de-miguel", "Miguel");
        user.becomeRenter();
        when(userRepository.findByEmail("miguel@test.com")).thenReturn(Optional.of(user));

        assertEquals(List.of("ROLE_RENTER"), rolesDe(service.loadUserByUsername("miguel@test.com")));
    }

    @Test
    void usuarioConPerfilDePropietarioRecibeSoloElRolOwner() {
        User user = new User("aitor@test.com", "hash-de-aitor", "Aitor");
        user.becomeOwner();
        when(userRepository.findByEmail("aitor@test.com")).thenReturn(Optional.of(user));

        assertEquals(List.of("ROLE_OWNER"), rolesDe(service.loadUserByUsername("aitor@test.com")));
    }

    @Test
    void usuarioConAmbosPerfilesRecibeLosDosRoles() {
        User user = new User("mixto@test.com", "hash", "Mixto");
        user.becomeOwner();
        user.becomeRenter();
        when(userRepository.findByEmail("mixto@test.com")).thenReturn(Optional.of(user));

        List<String> roles = rolesDe(service.loadUserByUsername("mixto@test.com"));

        assertEquals(2, roles.size());
        assertTrue(roles.contains("ROLE_OWNER"));
        assertTrue(roles.contains("ROLE_RENTER"));
    }

    @Test
    void devuelveElEmailComoUsuarioYLaContrasenaGuardadaSinCambiarla() {
        User user = new User("miguel@test.com", "hash-de-miguel", "Miguel");
        user.becomeRenter();
        when(userRepository.findByEmail("miguel@test.com")).thenReturn(Optional.of(user));

        UserDetails detalles = service.loadUserByUsername("miguel@test.com");

        assertEquals("miguel@test.com", detalles.getUsername());
        assertEquals("hash-de-miguel", detalles.getPassword());
    }

    @Test
    void usuarioSinPerfilNoPuedeIniciarSesion() {
        User user = new User("sin@test.com", "hash", "Sin perfil");
        when(userRepository.findByEmail("sin@test.com")).thenReturn(Optional.of(user));

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("sin@test.com"));
    }

    @Test
    void usuarioQueNoExisteNoPuedeIniciarSesion() {
        when(userRepository.findByEmail("nadie@test.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("nadie@test.com"));
    }
}
