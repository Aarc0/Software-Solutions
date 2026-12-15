package es.uclm.rental_platform.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;

@Service
public class UserService {
	private final UserRepository user_repo;
	private final PasswordEncoder passwordEncoder;
	
	public UserService(UserRepository user_repo, PropertyRepository property_repo, PasswordEncoder passwordEncoder)
	{
		this.user_repo = user_repo;
		this.passwordEncoder = passwordEncoder;
	}

	public User crear(String email, String pass, String name){
		//en el try catch se verifica que no exista el usuario pa evitar duplicados
		if(user_repo.existsByEmail(email)){
			throw new IllegalArgumentException("Este email ya esta registrado");
		}
		User user = new User(email, passwordEncoder.encode(pass), name);
		return user_repo.save(user);
	}

	
}
	
