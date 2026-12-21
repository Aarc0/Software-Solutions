/*
 * Rental Platform
 * Proyecto académico de Ingeniería del Software.
 */
package es.uclm.rental_platform.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Booking;
import es.uclm.rental_platform.domain.BookingApprovalStatus;
import es.uclm.rental_platform.domain.CancelPolicy;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.ReservationMode;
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
        return propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el inmueble solicitado"));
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
        if (bookingRepository.existsByProperty_IdAndApprovalStatusAndStartDateLessThanAndEndDateGreaterThan(
                propertyId, BookingApprovalStatus.PENDING, endDate, startDate)) {
            throw new IllegalArgumentException("Ya existe una solicitud pendiente para esas fechas");
        }
    }

    public double calculateTotalForProperty(Property property, LocalDate startDate, LocalDate endDate) {
        long nights = ChronoUnit.DAYS.between(startDate, endDate);
        return property.getNightPrice() * nights;
    }

    @Transactional(readOnly = true)
    public double calculateTotal(Long propertyId, LocalDate startDate, LocalDate endDate) {
        validateDates(startDate, endDate);
        Property property = findProperty(propertyId);
        ensureReservationMode(property, ReservationMode.DIRECT);
        ensureAvailable(propertyId, startDate, endDate);
        return calculateTotalForProperty(property, startDate, endDate);
    }

    @Transactional
    public Booking confirmPaidBooking(String email, Long propertyId, LocalDate startDate,
            LocalDate endDate, CancelPolicy cancelPolicy) {
        BookingContext context = prepareBooking(email, propertyId, startDate, endDate, cancelPolicy,
                ReservationMode.DIRECT);
        return saveBooking(context, startDate, endDate, cancelPolicy,
                BookingApprovalStatus.ACCEPTED, true, true);
    }

    /** Creates an unpaid request that the property's owner can review later. */
    @Transactional
    public Booking requestBooking(String email, Long propertyId, LocalDate startDate,
            LocalDate endDate, CancelPolicy cancelPolicy) {
        BookingContext context = prepareBooking(email, propertyId, startDate, endDate, cancelPolicy,
                ReservationMode.OWNER_APPROVAL);
        return saveBooking(context, startDate, endDate, cancelPolicy,
                BookingApprovalStatus.PENDING, false, false);
    }

    private BookingContext prepareBooking(String email, Long propertyId, LocalDate startDate,
            LocalDate endDate, CancelPolicy cancelPolicy, ReservationMode expectedMode) {
        validateDates(startDate, endDate);
        if (cancelPolicy == null) {
            throw new IllegalArgumentException("Debes seleccionar una política de cancelación");
        }

        Property property = findProperty(propertyId);
        ensureReservationMode(property, expectedMode);
        ensureAvailable(propertyId, startDate, endDate);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el usuario autenticado"));
        Renter renter = user.getRenter();
        if (renter == null) {
            throw new IllegalArgumentException("Solo los usuarios con perfil de inquilino pueden reservar");
        }
        return new BookingContext(property, renter);
    }

    private Booking saveBooking(BookingContext context, LocalDate startDate, LocalDate endDate,
            CancelPolicy cancelPolicy, BookingApprovalStatus approvalStatus, boolean active, boolean paid) {
        Booking booking = new Booking(context.property(), context.renter(), startDate, endDate, approvalStatus);
        booking.setCancelPolicy(cancelPolicy);
        booking.setTotalPrice(calculateTotalForProperty(context.property(), startDate, endDate));
        booking.setActive(active);
        booking.setPaid(paid);
        return bookingRepository.save(booking);
    }

    private record BookingContext(Property property, Renter renter) {
    }

    private void ensureReservationMode(Property property, ReservationMode expectedMode) {
        if (property.getReservationMode() != expectedMode) {
            throw new IllegalArgumentException("El inmueble no utiliza el modo de reserva seleccionado");
        }
    }

    @Transactional(readOnly = true)
    public List<Booking> findPendingRequestsForOwner(String ownerEmail) {
        if (ownerEmail == null || ownerEmail.isBlank()) {
            throw new IllegalArgumentException("El email del propietario es obligatorio");
        }
        return bookingRepository.findByProperty_Owner_User_EmailAndApprovalStatusOrderByStartDateAsc(
                ownerEmail, BookingApprovalStatus.PENDING);
    }

    /** Finds a pending request only when it belongs to the supplied owner. */
    @Transactional(readOnly = true)
    public Booking findPendingRequestForOwner(Long bookingId, String ownerEmail) {
        if (bookingId == null) {
            throw new IllegalArgumentException("El identificador de la reserva es obligatorio");
        }
        if (ownerEmail == null || ownerEmail.isBlank()) {
            throw new IllegalArgumentException("El email del propietario es obligatorio");
        }
        Optional<Booking> request = bookingRepository.findByIdAndProperty_Owner_User_EmailAndApprovalStatus(
                bookingId, ownerEmail, BookingApprovalStatus.PENDING);
        return request.orElseThrow(() -> new IllegalArgumentException(
                "La solicitud no existe o no pertenece al propietario autenticado"));
    }

    @Transactional
    public Booking acceptPendingRequest(Long bookingId, String ownerEmail) {
        Booking request = findPendingRequestForOwner(bookingId, ownerEmail);
        if (bookingRepository.existsByIdNotAndProperty_IdAndActiveTrueAndStartDateLessThanAndEndDateGreaterThan(
                bookingId, request.getProperty().getId(), request.getEndDate(), request.getStartDate())
                || bookingRepository.existsByIdNotAndProperty_IdAndApprovalStatusAndStartDateLessThanAndEndDateGreaterThan(
                        bookingId, request.getProperty().getId(), BookingApprovalStatus.PENDING,
                        request.getEndDate(), request.getStartDate())) {
            throw new IllegalArgumentException("Las fechas de la solicitud ya no están disponibles");
        }
        request.setApprovalStatus(BookingApprovalStatus.ACCEPTED);
        request.setActive(true);
        return bookingRepository.save(request);
    }

    @Transactional
    public Booking rejectPendingRequest(Long bookingId, String ownerEmail) {
        Booking request = findPendingRequestForOwner(bookingId, ownerEmail);
        request.setApprovalStatus(BookingApprovalStatus.REJECTED);
        request.setActive(false);
        return bookingRepository.save(request);
    }
}
