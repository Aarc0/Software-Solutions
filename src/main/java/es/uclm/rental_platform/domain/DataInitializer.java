package es.uclm.rental_platform.domain;

import java.util.regex.Pattern;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import es.uclm.rental_platform.repository.UserRepository;

@Configuration
public class DataInitializer {
    private static final String RENTER_TEST_CREDENTIAL = "renter";
    private static final String OWNER_TEST_CREDENTIAL = "owner";
    private static final Pattern BCRYPT_HASH =
            Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    @Bean
    CommandLineRunner init(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            userRepository.findAll().stream()
                    .filter(user -> !isBcryptHash(user.getPass()))
                    .forEach(user -> {
                        user.setPass(passwordEncoder.encode(user.getPass()));
                        userRepository.save(user);
                    });

            User renter = userRepository.findByEmail(RENTER_TEST_CREDENTIAL)
                    .orElseGet(() -> new User(RENTER_TEST_CREDENTIAL, "", "Renter de prueba"));
            renter.becomeRenter();
            renter.setPass(passwordEncoder.encode(RENTER_TEST_CREDENTIAL));
            userRepository.save(renter);

            User owner = userRepository.findByEmail(OWNER_TEST_CREDENTIAL)
                    .orElseGet(() -> new User(OWNER_TEST_CREDENTIAL, "", "Owner de prueba"));
            owner.becomeOwner();
            owner.setPass(passwordEncoder.encode(OWNER_TEST_CREDENTIAL));
            userRepository.save(owner);
        };
    }

    private boolean isBcryptHash(String password) {
        return password != null && BCRYPT_HASH.matcher(password).matches();
    }
}
