package es.uclm.rental_platform.service;

// el framework de pruebas 
import java.io.File;        // @Test: marca un método como prueba
import java.util.List;  // @BeforeEach: se ejecuta antes de CADA test
import java.util.Optional;  // @TempDir: carpeta temporal que se borra sola al terminar

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;  // Assert: compara valor esperado y real
import org.junit.jupiter.api.Test;  // Assert: comprueba que se lanza una excepción
import org.junit.jupiter.api.io.TempDir;   // crea un repositorio falso, sin base de datos
import static org.mockito.ArgumentMatchers.any;   // define qué responde el falso ("cuando te llamen, devuelve...")
import static org.mockito.Mockito.mock; // comprueba si se llamó a un método y cuántas veces
import static org.mockito.Mockito.never;  // "nunca": se usa dentro de verify
import static org.mockito.Mockito.verify; // "cualquier argumento", para no concretar el valor
import static org.mockito.Mockito.when; // archivo subido falso: nombre, tipo y contenido
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.PropertyRepository;  
import es.uclm.rental_platform.repository.UserRepository;      

class PropertyPublishServiceTest 
{
    @TempDir 
    File uploadSimulado;

    //!Arrange
    private final Property property = new Property(null, "calle 1", "piso", 50.0, 80);
    private PropertyRepository propertyRepo;
    private PropertyService service;

    //Como comenté esto es para que se ejecute antes de cada @Test
    @BeforeEach 
    void setUp()
    {
        //Crea la copia del PropertyRepository y guarda que pueda usar los distintos métodos como save, finAll...
        propertyRepo = mock(PropertyRepository.class);


        // por defecto devuelve un valor vacío según el tipo (null para objetos, 0, false,
        // colección vacía u Optional.empty). Como el servicio devuelve lo que le da save(),
        // le indicamos al mock que devuelva el mismo objeto que recibe, igual que el real.
        // Solo hace falta cuando el test comprueba el valor devuelto (CP-01 y CP-02).
        when(propertyRepo.save(any(Property.class))).thenAnswer(inv -> inv.getArgument(0));


        //Se llama al constructor de PropertyService para crear el servicio real a usar
        //PropertyRepo son los métodos de la base de datos
        //UserRepository se crea un falso aunque no se use aún en el service
        //La ruta a la carpeta temporal
        UserRepository userRepo = mock(UserRepository.class);

        User user = new User("correo@correo.com", "1234", "correo");
        user.becomeOwner();
        when(userRepo.findByEmail("correo@correo.com")).thenReturn(Optional.of(user));

        service = new PropertyService(propertyRepo, userRepo, uploadSimulado.getPath());
    }

    @Test //?CP-01 
    void shouldAcceptPropertyWhenNotProvidingPhotos()
    {
        //!Act
        Property resultado = service.crear(property,List.of(),"correo@correo.com");

        //!Assert
        assertNotNull(resultado.getOwner()); 
        assertEquals(property, resultado);
        verify(propertyRepo).save(property);
    }

    @Test //?CP-02
    void shouldAcceptPropertyWhenProvidingPhotos() 
    {
        //Nombre del archivo
        //Nombre original del archivo
        //Tipo del archivo
        //Contenido del archivo
        MockMultipartFile foto1 = new MockMultipartFile("fotos", "foto.png","image/png",new byte[]{1});
        MockMultipartFile foto2 = new MockMultipartFile("fotos", "foto.jpeg","image/jpg",new byte[]{1});
        MockMultipartFile foto3 = new MockMultipartFile("fotos", "foto.gif","image/gif",new byte[]{1});
        MockMultipartFile foto4 = new MockMultipartFile("fotos", "foto.webp","image/webp",new byte[]{1});

        List<MultipartFile> lista = List.of(foto1,foto2,foto3,foto4);

        //!Act
        Property resultado = service.crear(property,lista,"correo@correo.com");

        //!Assert
        assertEquals(property, resultado);      //confirma que el servicio devuelve o no el inmueble
        assertEquals(lista.size(), resultado.getPhotos().size()); //Confirma que a la propiedad añadida se la hayan añadido las fotos
        assertEquals(lista.size(), uploadSimulado.list().length); //Comprueba que el archivo se haya escrito en disco
        verify(propertyRepo).save(property); //Verifica que a propertyRepo se le llamo una vez a save pasandole una propiedad 
    }

    @Test //?CP-03
    void shouldRejectPropertyWhenProvidingPhotosWithWrongFormat()
    {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "archivo.pdf","application/pdf",new byte[]{1});

        //!Assert
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> service.crear(property,List.of(archivo),"correo@correo.com"));
        
        //Verifica que a propertyRepo nunca se le llamo a save con cualquier
        verify(propertyRepo,never()).save(any());
        assertEquals("Formato de imagen no permitido: application/pdf", error.getMessage());
        assertEquals(0, uploadSimulado.list().length); //Comprueba que no se ha escrito nada en disco
    }

}