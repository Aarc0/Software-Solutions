package es.uclm.rental_platform.service;

import java.time.LocalDate;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;

import es.uclm.rental_platform.domain.PropertySearchCriteria;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class PropertyServiceTest {
    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private UserRepository userRepository;

    private PropertyService propertyService;

    @BeforeEach
    void setUp() {
        propertyService = new PropertyService(propertyRepository, userRepository, "uploads");
    }

    @Test
    void listDevuelveLasPropiedadesCuandoHayInmuebles() {
        //Arrange se preparan 2 propiedades como datos de prueba
        Property primera = new Property(null, "Calle Mayor", "Piso", 50.0, 60);
        Property segunda = new Property(null, "Avenida España", "Casa", 75.0, 90);
        List<Property> propiedades = List.of(primera, segunda);

        when(propertyRepository.findAll()).thenReturn(propiedades);

        //Act se llama al método a comprobar
        List<Property> resultado = propertyService.list();

        //Assert comprueba el resultado
        assertEquals(propiedades, resultado);
        //assertEquals(List.of(primera), resultado);
        verify(propertyRepository).findAll();
    }

    @Test 
    void listDevuelveListaVaciaCuandoNoHayInmuebles(){
        //Arrange

        when(propertyRepository.findAll()).thenReturn(List.of());

        //Act se llama al método a comprobar
        List<Property> resultado = propertyService.list();

        //Assert
        assertTrue(resultado.isEmpty());
        verify(propertyRepository).findAll();
    }

    @Test
    void crearAsociaElInmuebleAlPerfilDePropietarioDelUsuario() {
        User user = new User("owner@example.com", "hashed", "Owner");
        user.becomeOwner();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(propertyRepository.save(any(Property.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Property result = propertyService.crear(1L, "Calle Mayor", "Piso", 75.0, 60);

        assertEquals(user.getOwner(), result.getOwner());
        assertEquals("Calle Mayor", result.getAddress());
        verify(propertyRepository).save(result);
    }

    @Test
void searchEliminaEspaciosDeLaCiudad() {
    // Arrange
    PropertySearchCriteria criteria = new PropertySearchCriteria();
    criteria.setCity("  Toledo  ");

    when(propertyRepository.search(
        eq("Toledo"),
        isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull()
    )).thenReturn(List.of());

    // Act
    List<Property> resultado = propertyService.search(criteria);

    // Assert
    assertTrue(resultado.isEmpty());

    verify(propertyRepository).search(
        eq("Toledo"),
        isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull()
    );
}
@Test
void searchInterpretaCiudadEnBlancoComoSinFiltro() {
    // Arrange
    PropertySearchCriteria criteria = new PropertySearchCriteria();
    criteria.setCity("   ");

    // Act
    propertyService.search(criteria);

    // Assert
    verify(propertyRepository).search(
        isNull(),
        isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull()
    );
}
@Test
void searchPropagaLasDosFechasCuandoAmbasExisten() {
    // Arrange
    LocalDate checkIn = LocalDate.of(2027, 6, 10);
    LocalDate checkOut = LocalDate.of(2027, 6, 15);
    PropertySearchCriteria criteria = new PropertySearchCriteria();
    criteria.setCheckIn(checkIn);
    criteria.setCheckOut(checkOut);

    // Act
    propertyService.search(criteria);

    // Assert
    verify(propertyRepository).search(
        isNull(),
        isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(), isNull(),
        eq(checkIn), eq(checkOut)
    );
}

@Test
void searchPermiteFechasDeEntradaYSalidaIguales() {
    LocalDate sameDate = LocalDate.of(2027, 6, 10);
    PropertySearchCriteria criteria = new PropertySearchCriteria();
    criteria.setCheckIn(sameDate);
    criteria.setCheckOut(sameDate);

    propertyService.search(criteria);

    verify(propertyRepository).search(
        isNull(),
        isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(), isNull(),
        eq(sameDate), eq(sameDate)
    );
}

@Test
void searchRechazaSalidaAnteriorAEntradaSinConsultarRepositorio() {
    PropertySearchCriteria criteria = new PropertySearchCriteria();
    criteria.setCheckIn(LocalDate.of(2027, 6, 11));
    criteria.setCheckOut(LocalDate.of(2027, 6, 10));

    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> propertyService.search(criteria)
    );

    assertEquals("La fecha de salida no puede ser anterior a la de entrada.", exception.getMessage());
    verifyNoInteractions(propertyRepository);
}

@Test
void searchIgnoraFechasCuandoSoloExisteUna() {
    // Arrange
    PropertySearchCriteria criteria = new PropertySearchCriteria();
    criteria.setCheckIn(LocalDate.of(2027, 6, 10));

    // Act
    propertyService.search(criteria);

    // Assert
    verify(propertyRepository).search(
        isNull(),
        isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull()
    );
}

@Test
void searchIgnoraFechasCuandoSoloExisteLaSalida() {
    // Arrange
    PropertySearchCriteria criteria = new PropertySearchCriteria();
    criteria.setCheckOut(LocalDate.of(2027, 6, 15));

    // Act
    propertyService.search(criteria);

    // Assert
    verify(propertyRepository).search(
        isNull(),
        isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull(), isNull(), isNull(), isNull(),
        isNull(), isNull()
    );
}

}
