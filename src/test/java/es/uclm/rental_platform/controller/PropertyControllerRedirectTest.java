package es.uclm.rental_platform.controller;

import java.security.Principal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;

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
        String resultado = controller.formulary(new ExtendedModelMap());

        // Assert
        assertEquals("Formulary", resultado);
    }

    // CP-04: Comprobar que se redirige al home
    @Test
    void shouldRedirectToHomeAfterPublishingProperty() 
    {
        // Arrange
        Property property = new Property(null, "piso", 50.0, 80);
        property.setCity("Ciudad");
        property.setStreet("calle 1");

        // Act
        String resultado = controller.publishProperty(property,
                new BeanPropertyBindingResult(property, "property"), null, new ExtendedModelMap());

        // Assert
        assertEquals("redirect:/", resultado);
        verify(propertyService).crear(property, null, "correo@correo.com");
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
