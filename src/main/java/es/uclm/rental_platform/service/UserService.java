package es.uclm.rental_platform.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;

@Service
public class UserService {
	private final UserRepository user_repo;
	private final PropertyRepository property_repo;
	private final PasswordEncoder passwordEncoder;
	
	public UserService(UserRepository user_repo, PropertyRepository property_repo, PasswordEncoder passwordEncoder){
		this.user_repo = user_repo;
		this.property_repo = property_repo;
		this.passwordEncoder = passwordEncoder;
	}

	public User crear(String email, String pass, String name){
		//en el try catch se verifica que no exista el usuario pa evitar duplicados
		if(user_repo.existsByEmail(email)){
			throw new IllegalArgumentException("Este email ya esta registrado");
		}
		User user = new User(email, pass, name);
		return user_repo.save(user);
	}

	@Transactional
	public User registrar(String email, String rawPassword, String name, String confirmation, String profile) {
		if (email == null || email.isBlank() || !email.contains("@")) {
			throw new IllegalArgumentException("Introduce un email válido.");
		}
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException("Introduce un nombre de usuario.");
		}
		if (rawPassword == null || rawPassword.isBlank()) {
			throw new IllegalArgumentException("Introduce una contraseña.");
		}
		if (!rawPassword.equals(confirmation)) {
			throw new IllegalArgumentException("Las contraseñas no coinciden.");
		}
		if (user_repo.existsByEmail(email.trim())) {
			throw new IllegalArgumentException("Este email ya está registrado.");
		}

		User user = new User(email.trim(), passwordEncoder.encode(rawPassword), name.trim());
		switch (profile == null ? "" : profile.trim().toLowerCase()) {
			case "owner" -> user.becomeOwner();
			case "renter" -> user.becomeRenter();
			default -> throw new IllegalArgumentException("Selecciona si quieres registrarte como propietario o inquilino.");
		}
		return user_repo.save(user);
	}

	@Transactional(readOnly = true)
	public Set<Property> obtenerListaDeseos(Long userId) {
		User user = buscarUsuarioConLista(userId);
		return Set.copyOf(user.getWishlistProperties());
	}

	@Transactional(readOnly = true)
	public List<Property> obtenerListaDeseos(String email) {
		User user = buscarUsuarioConLista(email);
		user.getWishlistProperties().forEach(property -> property.getPhotos().size());
		return new ArrayList<>(user.getWishlistProperties());
	}

	@Transactional(readOnly = true)
	public Set<Long> obtenerIdsListaDeseos(String email) {
		User user = user_repo.findByEmailWithWishlist(email)
			.orElseThrow(() -> new IllegalArgumentException("El usuario no existe: " + email));
		return user.getWishlistProperties().stream()
			.map(Property::getId)
			.collect(Collectors.toSet());
	}

	@Transactional
	public void agregarAListaDeseos(String email, Long propertyId) {
		User user = buscarUsuarioConLista(email);
		Property property = property_repo.findById(propertyId)
			.orElseThrow(() -> new IllegalArgumentException("La propiedad no existe: " + propertyId));

		user.getWishlistProperties().add(property);
		user_repo.save(user);
	}

	@Transactional
	public void quitarDeListaDeseos(String email, Long propertyId) {
		User user = buscarUsuarioConLista(email);
		user.getWishlistProperties().removeIf(property -> property.getId().equals(propertyId));
		user_repo.save(user);
	}

	@Transactional
	public void agregarAListaDeseos(Long userId, Long propertyId) {
		User user = buscarUsuarioConLista(userId);
		Property property = property_repo.findById(propertyId)
			.orElseThrow(() -> new IllegalArgumentException("La propiedad no existe: " + propertyId));

		user.getWishlistProperties().add(property);
		user_repo.save(user);
	}

	@Transactional
	public void quitarDeListaDeseos(Long userId, Long propertyId) {
		User user = buscarUsuarioConLista(userId);
		user.getWishlistProperties().removeIf(property -> property.getId().equals(propertyId));
		user_repo.save(user);
	}

	private User buscarUsuarioConLista(Long userId) {
		return user_repo.findByIdWithWishlist(userId)
			.orElseThrow(() -> new IllegalArgumentException("El usuario no existe: " + userId));
	}

	private User buscarUsuarioConLista(String email) {
		return user_repo.findByEmailWithWishlist(email)
			.orElseThrow(() -> new IllegalArgumentException("El usuario no existe: " + email));
	}

	
}
	

