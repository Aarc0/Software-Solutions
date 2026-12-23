package es.uclm.rental_platform.controller;

import java.security.Principal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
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
        property.setCity("Toledo");
        property.setStreet("calle 1");
        Principal principal = mock(Principal.class);
        when(principal.getName()).thenReturn("correo@correo.com");
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.hasErrors()).thenReturn(false);
        Model model = mock(Model.class);

        // Act
        String resultado = controller.publishProperty(property, bindingResult, null, model, principal);

        // Assert
        assertEquals("redirect:/", resultado);
        verify(propertyService).crear(property, null, "correo@correo.com");
    }

}
