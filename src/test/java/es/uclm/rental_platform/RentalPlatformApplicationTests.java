package es.uclm.rental_platform;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Prueba de humo: comprueba que la aplicación completa arranca.
 * Necesita el archivo .env con la configuración de la base de datos.
 * Sin @SpringBootTest este test no probaría nada, porque estaría vacío y siempre pasaría.
 */
@SpringBootTest
class RentalPlatformApplicationTests {

	@Test
	void contextLoads() {
		// Si el contexto de Spring no arranca, el test falla antes de llegar aquí.
	}

}
