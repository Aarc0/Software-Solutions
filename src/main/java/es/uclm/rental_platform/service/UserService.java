package es.uclm.rental_platform.service;

import org.springframework.stereotype.Service;


import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;

@Service
public class UserService {
	private final UserRepository user_repo;
	
	public UserService(UserRepository user_repo, PropertyRepository property_repo){
		this.user_repo = user_repo;
		
	}

	public User crear(String email, String pass, String name, boolean owner, boolean renter){
		if (!owner && !renter) {
			throw new IllegalArgumentException("El usuario debe tener al menos un perfil");
		}
		//en el try catch se verifica que no exista el usuario pa evitar duplicados
		if(user_repo.existsByEmail(email)){
			throw new IllegalArgumentException("Este email ya esta registrado");
		}
		User user = new User(email, pass, name);
		if (owner) user.becomeOwner();
		if (renter) user.becomeRenter();
		return user_repo.save(user);
	}

	
}
	

