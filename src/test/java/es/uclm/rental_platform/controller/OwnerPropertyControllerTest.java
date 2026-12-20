package es.uclm.rental_platform.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.Principal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.ReservationMode;
import es.uclm.rental_platform.service.PropertyService;

class OwnerPropertyControllerTest {

    private PropertyService propertyService;
    private OwnerPropertyController controller;

    @BeforeEach
    void setUp() {
        propertyService = mock(PropertyService.class);
        controller = new OwnerPropertyController(propertyService);
    }

    @Test
    void shouldShowEditFormForAuthenticatedOwner() {
        Principal principal = () -> "owner@test.com";
        Property property = new Property(null, "Calle 1", "piso", 80.0, 75);
        ExtendedModelMap model = new ExtendedModelMap();
        when(propertyService.findOwnedProperty(1L, principal.getName())).thenReturn(property);

        String view = controller.editReservationMode(1L, principal, model);

        assertEquals("EditProperty", view);
        assertEquals(property, model.get("property"));
        assertEquals(ReservationMode.values().length, ((ReservationMode[]) model.get("reservationModes")).length);
        verify(propertyService).findOwnedProperty(1L, principal.getName());
    }

    @Test
    void shouldUpdateModeAndRedirectHome() {
        Principal principal = () -> "owner@test.com";

        String view = controller.updateReservationMode(1L, ReservationMode.OWNER_APPROVAL, principal,
                new ExtendedModelMap());

        assertEquals("redirect:/", view);
        verify(propertyService).updateReservationMode(1L, principal.getName(), ReservationMode.OWNER_APPROVAL);
    }
}
