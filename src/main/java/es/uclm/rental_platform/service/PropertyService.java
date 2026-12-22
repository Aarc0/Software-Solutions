package es.uclm.rental_platform.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import es.uclm.rental_platform.domain.Photos;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.ReservationMode;
import es.uclm.rental_platform.domain.PropertySearchCriteria;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;

@Service 
public class PropertyService 
{
    private final PropertyRepository property_repo;
    private final UserRepository user_repo;
    private final Path uploadDirectory;
    //Constructor
    
    public PropertyService(PropertyRepository property_repo, UserRepository user_repo, @Value("${app.upload.dir:uploads}") String uploadDirectory)
    {
        this.property_repo = property_repo;
        this.user_repo = user_repo;
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    @Deprecated
    public Property crear(Property property)
    {
        return property_repo.save(property);
    }

    @Deprecated
    public Property crear(Long ownerId, String address, String type, Double nightPrice, int surface)
    {
        User user = user_repo.findById(ownerId)
            .orElseThrow(() -> new IllegalArgumentException("El usuario que se ha intentado obtener no existe"));
        Property property = new Property(user.getOwner(), address, type, nightPrice, surface);
        return property_repo.save(property);
    }

    public List<Property> findAll()
    {
        return property_repo.findAll();
    }

    @Transactional
    public Property crearParaPropietario(Property property, List<MultipartFile> photos, String ownerEmail) {
        User ownerUser = findOwnerUser(ownerEmail);
        property.setOwner(ownerUser.getOwner());
        if (property.getReservationMode() == null) {
            property.setReservationMode(ReservationMode.DIRECT);
        }
        return crear(property, photos);
    }

    @Transactional(readOnly = true)
    public Property findOwnedProperty(Long propertyId, String ownerEmail) {
        if (propertyId == null) {
            throw new IllegalArgumentException("El identificador del inmueble es obligatorio");
        }
        Property property = property_repo.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("El inmueble solicitado no existe"));
        User ownerUser = findOwnerUser(ownerEmail);
        if (property.getOwner() == null || !ownerUser.getEmail().equals(property.getOwner().getUser().getEmail())) {
            throw new IllegalArgumentException("El inmueble no pertenece al propietario autenticado");
        }
        return property;
    }

    @Transactional
    public Property updateReservationMode(Long propertyId, String ownerEmail, ReservationMode reservationMode) {
        if (reservationMode == null) {
            throw new IllegalArgumentException("El modo de reserva es obligatorio");
        }
        Property property = findOwnedProperty(propertyId, ownerEmail);
        property.setReservationMode(reservationMode);
        return property_repo.save(property);
    }

    private User findOwnerUser(String ownerEmail) {
        if (ownerEmail == null || ownerEmail.isBlank()) {
            throw new IllegalArgumentException("El email del propietario es obligatorio");
        }
        User user = user_repo.findByEmail(ownerEmail)
                .orElseThrow(() -> new IllegalArgumentException("El propietario autenticado no existe"));
        if (!user.isOwner()) {
            throw new IllegalArgumentException("Solo el propietario puede gestionar el modo de reserva");
        }
        return user;
    }

    public Property crear(Property property, List<MultipartFile> photos)
    {
        Optional<User> consulta = user_repo.findByEmail(correoPropietario);
        if (consulta.isEmpty())
        {
            throw new IllegalArgumentException("El usuario con email " + correoPropietario + " no existe");
        }

        property.setOwner(consulta.get().getOwner());

        List<MultipartFile> uploadedPhotos = photos == null
            ? List.of()
            : photos.stream()
                .filter(photo -> photo != null && !photo.isEmpty())
                .toList();

        if (uploadedPhotos.isEmpty()) {
            return crear(property);
        }

        List<String> extensions = uploadedPhotos.stream()
            .map(this::imageExtension)
            .toList();
        List<Path> savedFiles = new ArrayList<>();

        try {
            Files.createDirectories(uploadDirectory);

            for (int i = 0; i < uploadedPhotos.size(); i++) {
                String fileName = UUID.randomUUID() + extensions.get(i);
                Path destination = uploadDirectory.resolve(fileName);
                savedFiles.add(destination);
                uploadedPhotos.get(i).transferTo(destination);
                
                //!DEFECTO DELIBERADO, COMENTAR ESTA LINEA HACE QUE SALTE ERROR
                property.getPhotos().add(new Photos("/uploads/" + fileName, property));
            }

            return property_repo.save(property);
        } catch (IOException e) {
            UncheckedIOException failure = new UncheckedIOException("No se pudieron guardar las imágenes", e);
            deleteUploadedFiles(savedFiles, failure);
            throw failure;
        } catch (RuntimeException e) {
            deleteUploadedFiles(savedFiles, e);
            throw e;
        }
    }

    private String imageExtension(MultipartFile photo)
    {
        String contentType = photo.getContentType();
        if (contentType == null) {
            throw new IllegalArgumentException("No se pudo determinar el formato de una imagen");
        }

        return switch (contentType.toLowerCase(Locale.ROOT)) {
            case "image/jpeg", "image/jpg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/gif" -> ".gif";
            case "image/webp" -> ".webp";
            default -> throw new IllegalArgumentException("Formato de imagen no permitido: " + contentType);
        };
    }

    private void deleteUploadedFiles(List<Path> files, Exception failure)
    {
        for (Path file : files) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
        }
    }

    @Deprecated
    public Property crear(String email, String address, String type, Double nightPrice, int surface)
    {
        Optional<User> consulta = user_repo.findByEmail(email);
        if (consulta.isEmpty())
        {
            throw new IllegalArgumentException("El usuario con email " + email + " no existe");
        }

        return crear(consulta.get().getId(), address, type, nightPrice, surface);
    }

    public List<Property> list(){
        return property_repo.findAll();
    }

    public List<Property> search(PropertySearchCriteria criteria) {
        String city = criteria.getCity() == null || criteria.getCity().isBlank()
            ? null : criteria.getCity().trim();
        LocalDate checkIn = criteria.getCheckIn();
        LocalDate checkOut = criteria.getCheckOut();
        if (checkIn == null || checkOut == null) {
            checkIn = null;
            checkOut = null;
        } else if (checkOut.isBefore(checkIn)) {
            throw new IllegalArgumentException("La fecha de salida no puede ser anterior a la de entrada.");
        }
        return property_repo.search(city, criteria.getMaxPrice(), criteria.getMinRooms(),
            criteria.getMinSurface(), criteria.getPool(), criteria.getWifi(), criteria.getGarage(),
            criteria.getTerrace(), criteria.getAirCon(), criteria.getPetsAllowed(),
            criteria.getCanSmoke(), criteria.getOnlyGirls(), criteria.getOnlyBoys(), checkIn, checkOut);
    }

    public Optional<Property> findById(Long id){
        return property_repo.findById(id);
    }
}
