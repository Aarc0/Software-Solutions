/*
 * Rental Platform
 * Proyecto académico de Ingeniería del Software.
 */
package es.uclm.rental_platform.service;

import java.util.List;

import org.springframework.stereotype.Service;

import es.uclm.rental_platform.domain.Booking;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.BookingRepository;
import es.uclm.rental_platform.repository.UserRepository;

/** Aplica las reglas para consultar la información del perfil. */
@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    public ProfileService(UserRepository userRepository, BookingRepository bookingRepository) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
    }

    // Solo consulta reservas si el usuario tiene perfil de inquilino.
    public List<Booking> findBookingsForUser(String email) {
        return userRepository.findByEmail(email)
                .filter(User::isRenter)
                .map(user -> bookingRepository.findByRenter_User_EmailOrderByStartDateDesc(email))
                .orElseGet(List::of);
    }
}
