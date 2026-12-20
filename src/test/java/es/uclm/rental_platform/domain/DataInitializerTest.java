package es.uclm.rental_platform.domain;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import es.uclm.rental_platform.repository.UserRepository;

/**
 * Prueba el cifrado de contraseñas que hace DataInitializer al arrancar.
 * Los usuarios de demostración (renter y owner) son temporales y no se prueban aquí.
 * Está en el mismo paquete que DataInitializer porque su método init no es público.
 * No arranca Spring: el repositorio es un simulado y el cifrado es BCrypt de verdad.
 */
class DataInitializerTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        // Por defecto no hay usuarios guardados; cada test añade los que necesita.
        when(userRepository.findAll()).thenReturn(new ArrayList<>());
    }

    private void ejecutarInit() throws Exception {
        new DataInitializer().init(userRepository, passwordEncoder).run();
    }

    @Test
    void unaContrasenaEnTextoPlanoYaExistenteSeCifra() throws Exception {
        User antiguo = new User("antiguo@test.com", "1234", "Antiguo");
        when(userRepository.findAll()).thenReturn(List.of(antiguo));

        ejecutarInit();

        assertNotEquals("1234", antiguo.getPass()); // ya no está en texto plano
        assertTrue(passwordEncoder.matches("1234", antiguo.getPass())); // y sigue siendo la misma contraseña
    }

    @Test
    void unaContrasenaYaCifradaNoSeVuelveACifrar() throws Exception {
        String hash = passwordEncoder.encode("1234");
        User cifrado = new User("cifrado@test.com", hash, "Cifrado");
        when(userRepository.findAll()).thenReturn(List.of(cifrado));

        ejecutarInit();

        assertEquals(hash, cifrado.getPass()); // si se cifrara otra vez, el usuario no podría entrar
    }
}
