/*
 * Rental Platform
 * Proyecto académico de Ingeniería del Software.
 */
package es.uclm.rental_platform.repository;

import java.util.List;
import java.time.LocalDate;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import es.uclm.rental_platform.domain.Booking;

/** Consultas de persistencia necesarias para gestionar reservas. */
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Recupera las reservas del usuario y carga el inmueble para mostrarlo en el perfil.
    @EntityGraph(attributePaths = {"property", "property.photos"})
    List<Booking> findByRenter_User_EmailOrderByStartDateDesc(String email);

    boolean existsByProperty_IdAndActiveTrueAndStartDateLessThanAndEndDateGreaterThan(
            Long propertyId, LocalDate endDate, LocalDate startDate);
}
