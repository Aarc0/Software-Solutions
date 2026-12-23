package es.uclm.rental_platform.controller;

import java.security.Principal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.service.PropertyService;

class PropertyControllerRedirectTest {

    private PropertyService propertyService;
    private PropertyController controller;

    @BeforeEach
    void setUp() {
        // Creamos un servicio simulado
        propertyService = mock(PropertyService.class);

        // Creamos el controlador real
        controller = new PropertyController(propertyService);
    }


    // CP-04: Comprobar que se redirige al home
    @Test
    void shouldRedirectToHomeAfterPublishingProperty() 
    {
        // Arrange
        Property property = new Property(null, "calle 1", "piso", 50.0, 80);
        Principal principal = mock(Principal.class);
        when(principal.getName()).thenReturn("correo@correo.com");

        // Act
        String resultado = controller.publishProperty(property, null, null, null, principal);

        // Assert
        assertEquals("redirect:/", resultado);
        verify(propertyService).crear(property, null, "correo@correo.com");
    }

}
