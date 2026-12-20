package es.uclm.rental_platform.service;

import java.util.List;
import java.util.regex.Pattern;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;

@Service
public class UserService {
    private static final String USER_EMAIL_REQUIRED_MESSAGE = "El email del usuario es obligatorio";
    private static final String USER_NOT_FOUND_MESSAGE_PREFIX = "El usuario no existe: ";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PropertyRepository propertyRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.propertyRepository = propertyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Retained for callers that only use user registration. */
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this(userRepository, null, passwordEncoder);
    }

    public User crear(String email, String pass, String name) {
        return crear(email, pass, name, false, true);
    }

    public User crear(String email, String pass, String name, boolean owner, boolean renter) {
        validateRegistration(email, pass, name);
        if (!owner && !renter) {
            throw new IllegalArgumentException("El usuario debe tener al menos un perfil");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Este email ya esta registrado");
        }
        User user = new User(email, passwordEncoder.encode(pass), name);
        if (owner) {
            user.becomeOwner();
        }
        if (renter) {
            user.becomeRenter();
        }
        return userRepository.save(user);
    }

    @Transactional
    public User crearConFavorito(String email, String pass, String name, Long propertyId) {
        validatePropertyId(propertyId);
        User user = crear(email, pass, name);
        addFavorite(user, propertyId);
        return user;
    }

    @Transactional
    public User crearConFavorito(String email, String pass, String name, Long propertyId,
            boolean owner, boolean renter) {
        validatePropertyId(propertyId);
        User user = crear(email, pass, name, owner, renter);
        addFavorite(user, propertyId);
        return user;
    }

    private void validateRegistration(String email, String pass, String name) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(USER_EMAIL_REQUIRED_MESSAGE);
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("El email no tiene un formato válido");
        }
        if (pass == null || pass.isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio");
        }
    }

    @Transactional(readOnly = true)
    public Set<Property> obtenerListaDeseos(Long userId) {
        return Set.copyOf(findUserWithWishlist(userId).getWishlistProperties());
    }

    @Transactional(readOnly = true)
    public List<Property> obtenerListaDeseos(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(USER_EMAIL_REQUIRED_MESSAGE);
        }
        User user = userRepository.findByEmailWithWishlist(email)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND_MESSAGE_PREFIX + email));
        return List.copyOf(user.getWishlistProperties());
    }

    @Transactional(readOnly = true)
    public Set<Long> obtenerIdsListaDeseos(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(USER_EMAIL_REQUIRED_MESSAGE);
        }
        User user = userRepository.findByEmailWithWishlist(email)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND_MESSAGE_PREFIX + email));
        return user.getWishlistProperties().stream()
                .map(Property::getId)
                .collect(Collectors.toUnmodifiableSet());
    }

    @Transactional
    public void agregarAListaDeseos(Long userId, Long propertyId) {
        User user = findUserWithWishlist(userId);
        addFavorite(user, propertyId);
    }

    @Transactional
    public void agregarAListaDeseos(String email, Long propertyId) {
        User user = findUserWithWishlist(email);
        addFavorite(user, propertyId);
    }

    @Transactional
    public void quitarDeListaDeseos(Long userId, Long propertyId) {
        validatePropertyId(propertyId);
        User user = findUserWithWishlist(userId);
        user.removeWishlistProperty(propertyId);
        userRepository.save(user);
    }

    @Transactional
    public void quitarDeListaDeseos(String email, Long propertyId) {
        validatePropertyId(propertyId);
        User user = findUserWithWishlist(email);
        user.removeWishlistProperty(propertyId);
        userRepository.save(user);
    }

    private User findUserWithWishlist(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("El identificador del usuario es obligatorio");
        }
        return userRepository.findByIdWithWishlist(userId)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND_MESSAGE_PREFIX + userId));
    }

    private User findUserWithWishlist(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(USER_EMAIL_REQUIRED_MESSAGE);
        }
        return userRepository.findByEmailWithWishlist(email)
                .orElseThrow(() -> new IllegalArgumentException(USER_NOT_FOUND_MESSAGE_PREFIX + email));
    }

    private Property findProperty(Long propertyId) {
        validatePropertyId(propertyId);
        if (propertyRepository == null) {
            throw new IllegalStateException("El repositorio de propiedades no está configurado");
        }
        return propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("La propiedad no existe: " + propertyId));
    }

    private void addFavorite(User user, Long propertyId) {
        Property property = findProperty(propertyId);
        user.addWishlistProperty(property);
        userRepository.save(user);
    }

    private void validatePropertyId(Long propertyId) {
        if (propertyId == null) {
            throw new IllegalArgumentException("El identificador de la propiedad es obligatorio");
        }
    }
}
	
