package es.uclm.rental_platform.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User crear(String email, String pass, String name) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Este email ya esta registrado");
        }
        User user = new User(email, passwordEncoder.encode(pass), name);
        // por defecto damos perfil de inquilino para poder reservar
        user.becomeRenter();
        return userRepository.save(user);
    }
}
	
