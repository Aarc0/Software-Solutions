package es.uclm.rental_platform.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import es.uclm.rental_platform.domain.PropertySearchCriteria;
import es.uclm.rental_platform.service.PropertyService;
import es.uclm.rental_platform.service.UserService;

class HomeControllerTest {

    @Test
    void getListDevuelveLaVistaList() throws Exception {
        // Arrange: preparar el servicio simulado y el controlador web.
        PropertyService propertyService = mock(PropertyService.class);
        UserService userService = mock(UserService.class);
        when(propertyService.search(any(PropertySearchCriteria.class)))
            .thenReturn(List.of());

        MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new HomeController(propertyService, userService))
            .setViewResolvers((viewName, locale) -> (model, request, response) -> { })
            .build();

        // Act: solicitar el listado.
        mockMvc.perform(get("/List"))
            // Assert: comprobar respuesta, vista y atributo del modelo.
            .andExpect(status().isOk())
            .andExpect(view().name("List"))
            .andExpect(model().attributeExists("properties"));

        // Assert: comprobar que el controlador consulta el servicio.
        verify(propertyService).search(any(PropertySearchCriteria.class));
    }
}
