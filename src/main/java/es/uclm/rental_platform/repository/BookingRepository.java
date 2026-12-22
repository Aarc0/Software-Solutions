/*
 * Rental Platform
 * Proyecto académico de Ingeniería del Software.
 */
package es.uclm.rental_platform.repository;

import java.util.List;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import es.uclm.rental_platform.domain.Booking;
import es.uclm.rental_platform.domain.BookingApprovalStatus;

/** Consultas de persistencia necesarias para gestionar reservas. */
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Recupera las reservas del usuario y carga el inmueble para mostrarlo en el perfil.
    @EntityGraph(attributePaths = {"property", "property.photos"})
    List<Booking> findByRenter_User_EmailOrderByStartDateDesc(String email);

    // Load only pending requests for properties owned by the authenticated user.
    @EntityGraph(attributePaths = {"property", "renter", "renter.user"})
    List<Booking> findByProperty_Owner_User_EmailAndApprovalStatusOrderByStartDateAsc(
            String ownerEmail, BookingApprovalStatus approvalStatus);

    @EntityGraph(attributePaths = {"property", "renter", "renter.user"})
    Optional<Booking> findByIdAndProperty_Owner_User_EmailAndApprovalStatus(
            Long bookingId, String ownerEmail, BookingApprovalStatus approvalStatus);

    boolean existsByProperty_IdAndActiveTrueAndStartDateLessThanAndEndDateGreaterThan(
            Long propertyId, LocalDate endDate, LocalDate startDate);

    boolean existsByProperty_IdAndApprovalStatusAndStartDateLessThanAndEndDateGreaterThan(
            Long propertyId, BookingApprovalStatus approvalStatus, LocalDate endDate, LocalDate startDate);

    boolean existsByIdNotAndProperty_IdAndActiveTrueAndStartDateLessThanAndEndDateGreaterThan(
            Long bookingId, Long propertyId, LocalDate endDate, LocalDate startDate);

    boolean existsByIdNotAndProperty_IdAndApprovalStatusAndStartDateLessThanAndEndDateGreaterThan(
            Long bookingId, Long propertyId, BookingApprovalStatus approvalStatus,
            LocalDate endDate, LocalDate startDate);
}
