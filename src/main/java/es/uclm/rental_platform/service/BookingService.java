/*
 * Rental Platform
 * Proyecto académico de Ingeniería del Software.
 */
package es.uclm.rental_platform.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Booking;
import es.uclm.rental_platform.domain.CancelPolicy;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.Renter;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.BookingRepository;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;

/** Gestiona las reservas confirmadas tras completar el pago simulado. */
@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    public BookingService(BookingRepository bookingRepository,
            PropertyRepository propertyRepository, UserRepository userRepository, Clock clock) {
        this.bookingRepository = bookingRepository;
        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Property findProperty(Long propertyId) {
        return findPropertyFromRepository(propertyId);
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Debes indicar las fechas de entrada y salida");
        }
        if (startDate.isBefore(LocalDate.now(clock))) {
            throw new IllegalArgumentException("La fecha de entrada no puede estar en el pasado");
        }
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("La fecha de salida debe ser posterior a la de entrada");
        }
    }

    private void ensureAvailable(Long propertyId, LocalDate startDate, LocalDate endDate) {
        if (bookingRepository.existsByProperty_IdAndActiveTrueAndStartDateLessThanAndEndDateGreaterThan(
                propertyId, endDate, startDate)) {
            throw new IllegalArgumentException("El inmueble ya está reservado para esas fechas");
        }
    }

    public double calculateTotalForProperty(Property property, LocalDate startDate, LocalDate endDate) {
        long nights = ChronoUnit.DAYS.between(startDate, endDate);
        return property.getNightPrice() * nights;
    }

    @Transactional(readOnly = true)
    public double calculateTotal(Long propertyId, LocalDate startDate, LocalDate endDate) {
        validateDates(startDate, endDate);
        Property property = findPropertyFromRepository(propertyId);
        ensureAvailable(propertyId, startDate, endDate);
        return calculateTotalForProperty(property, startDate, endDate);
    }

    @Transactional
    public Booking confirmPaidBooking(String email, Long propertyId, LocalDate startDate,
            LocalDate endDate, CancelPolicy cancelPolicy) {
        validateDates(startDate, endDate);
        if (cancelPolicy == null) {
            throw new IllegalArgumentException("Debes seleccionar una política de cancelación");
        }

        Property property = findPropertyFromRepository(propertyId);
        ensureAvailable(propertyId, startDate, endDate);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el usuario autenticado"));
        Renter renter = user.getRenter();
        if (renter == null) {
            throw new IllegalArgumentException("Solo los usuarios con perfil de inquilino pueden reservar");
        }

        Booking booking = new Booking(property, renter, startDate, endDate);
        booking.setCancelPolicy(cancelPolicy);
        booking.setTotalPrice(calculateTotalForProperty(property, startDate, endDate));
        booking.setActive(true);
        booking.setPaid(true);
        return bookingRepository.save(booking);
    }

    private Property findPropertyFromRepository(Long propertyId) {
        return propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("El inmueble solicitado no existe"));
    }
}
