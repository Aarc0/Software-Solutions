package es.uclm.rental_platform.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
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

    // CP-05: Comprobar que se muestra el formulario
    @Test
    void shouldShowFormWhenAccessingPublish() {

        // Act
        String resultado = controller.formulary();

        // Assert
        assertEquals("Formulary", resultado);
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
        String resultado = controller.publishProperty(property, null, principal);

        // Assert
        assertEquals("redirect:/", resultado);
        verify(propertyService).crear(property, null, "correo@correo.com");
    }

    @Test
    void shouldAssociatePublishedPropertyWithAuthenticatedOwner() {
        Property property = new Property(null, "calle 2", "piso", 60.0, 90);
        Principal principal = () -> "owner@test.com";

        String result = controller.publishPropertyForOwner(property, null, principal);

        assertEquals("redirect:/", result);
        verify(propertyService).crearParaPropietario(property, null, principal.getName());
    }

    // CP-06: Comprobar que se muestra error cuando falla la publicación
    @Test
    void shouldShowErrorWhenPublishingFails() {

        // Arrange
        RuntimeException error = new RuntimeException("Error simulado");
        
        // Act
        String resultado = controller.handleError(error);

        // Assert
        assertEquals("error", resultado);
    }
}
