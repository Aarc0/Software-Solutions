package es.uclm.rental_platform.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Booking;
import es.uclm.rental_platform.domain.BookingApprovalStatus;
import es.uclm.rental_platform.domain.CancelPolicy;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.ReservationMode;
import es.uclm.rental_platform.domain.User;
import es.uclm.rental_platform.repository.BookingRepository;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UserRepository;
import es.uclm.rental_platform.service.BookingService;
import es.uclm.rental_platform.service.PropertyService;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:owner_booking_decisions;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
@Transactional
class OwnerBookingDecisionIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private PropertyService propertyService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MockMvc mockMvc;

    @PersistenceContext
    private EntityManager entityManager;

    private User owner;
    private User renter;
    private Property property;
    private Booking request;

    @BeforeEach
    void setUp() {
        owner = new User("integration-owner@test.com", "hashed", "Owner integración");
        owner.becomeOwner();
        owner = userRepository.save(owner);

        renter = new User("integration-renter@test.com", "hashed", "Inquilino integración");
        renter.becomeRenter();
        renter = userRepository.save(renter);

        property = new Property(owner.getOwner(), "Dirección integración única", "piso", 80.0, 75);
        property.setCity("Toledo");
        property.setStreet("Calle integración");
        property.setPortal("1");
        property.setFloor("1º");
        property = propertyRepository.save(property);
        request = new Booking(property, renter.getRenter(), LocalDate.of(2027, 1, 10),
                LocalDate.of(2027, 1, 12), BookingApprovalStatus.PENDING);
        request.setCancelPolicy(CancelPolicy.REFUNDABLE);
        request.setTotalPrice(160.0);
        request = bookingRepository.save(request);
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void shouldListPendingRequestsOnlyForTheirOwner() {
        List<Booking> requests = bookingService.findPendingRequestsForOwner(owner.getEmail());

        assertEquals(1, requests.size());
        assertEquals(request.getId(), requests.get(0).getId());
        assertEquals(owner.getEmail(), requests.get(0).getProperty().getOwner().getUser().getEmail());
    }

    @Test
    void shouldPersistOwnerAcceptance() {
        Booking accepted = bookingService.acceptPendingRequest(request.getId(), owner.getEmail());
        entityManager.flush();
        entityManager.clear();

        Booking persisted = bookingRepository.findById(request.getId()).orElseThrow();
        assertEquals(BookingApprovalStatus.ACCEPTED, persisted.getApprovalStatus());
        assertTrue(persisted.isActive());
        assertFalse(persisted.isPaid());
        assertEquals(request.getId(), accepted.getId());
    }

    @Test
    void shouldPersistTenantRequestAndCompleteOwnerAcceptanceFlow() {
        propertyService.updateReservationMode(property.getId(), owner.getEmail(), ReservationMode.OWNER_APPROVAL);
        Booking pending = bookingService.requestBooking(renter.getEmail(), property.getId(),
                LocalDate.of(2027, 2, 10), LocalDate.of(2027, 2, 13), CancelPolicy.REFUNDABLE);
        assertEquals(BookingApprovalStatus.PENDING, pending.getApprovalStatus());
        assertFalse(pending.isActive());
        assertFalse(pending.isPaid());

        Booking accepted = bookingService.acceptPendingRequest(pending.getId(), owner.getEmail());
        entityManager.flush();
        entityManager.clear();

        Booking persisted = bookingRepository.findById(pending.getId()).orElseThrow();
        assertEquals(BookingApprovalStatus.ACCEPTED, persisted.getApprovalStatus());
        assertTrue(persisted.isActive());
        assertFalse(persisted.isPaid());
        assertEquals(pending.getId(), accepted.getId());
    }

    @Test
    void shouldPersistTenantRequestAndCompleteOwnerRejectionFlow() {
        propertyService.updateReservationMode(property.getId(), owner.getEmail(), ReservationMode.OWNER_APPROVAL);
        Booking pending = bookingService.requestBooking(renter.getEmail(), property.getId(),
                LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 13), CancelPolicy.REFUNDABLE);

        Booking rejected = bookingService.rejectPendingRequest(pending.getId(), owner.getEmail());
        entityManager.flush();
        entityManager.clear();

        Booking persisted = bookingRepository.findById(pending.getId()).orElseThrow();
        assertEquals(BookingApprovalStatus.REJECTED, persisted.getApprovalStatus());
        assertFalse(persisted.isActive());
        assertFalse(persisted.isPaid());
        assertEquals(pending.getId(), rejected.getId());
    }

    @Test
    void shouldPersistOwnerRejectionAndRejectDecisionByAnotherOwner() {
        User otherOwner = new User("other-integration-owner@test.com", "hashed", "Otro propietario");
        otherOwner.becomeOwner();
        userRepository.save(otherOwner);

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.rejectPendingRequest(request.getId(), otherOwner.getEmail()));
        Booking rejected = bookingService.rejectPendingRequest(request.getId(), owner.getEmail());
        entityManager.flush();
        entityManager.clear();

        Booking persisted = bookingRepository.findById(request.getId()).orElseThrow();
        assertEquals(BookingApprovalStatus.REJECTED, persisted.getApprovalStatus());
        assertFalse(persisted.isActive());
        assertFalse(persisted.isPaid());
        assertEquals(request.getId(), rejected.getId());
    }

    @Test
    void shouldAllowOwnerAndDenyRenterOnOwnerRequestsPage() throws Exception {
        mockMvc.perform(get("/propietario/solicitudes").session(sessionWithRole(owner.getEmail(), "ROLE_OWNER")))
                .andExpect(status().isOk())
                .andExpect(view().name("owner-booking-requests"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Solicitudes pendientes")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Aceptar")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Rechazar")));

        mockMvc.perform(get("/propietario/solicitudes").session(sessionWithRole(renter.getEmail(), "ROLE_RENTER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldDefaultPropertyToDirectAndPersistOwnerModeChangesWithoutChangingExistingBookings() {
        assertEquals(ReservationMode.DIRECT, property.getReservationMode());
        Booking existingDirectBooking = bookingService.confirmPaidBooking(renter.getEmail(), property.getId(),
                LocalDate.of(2027, 4, 10), LocalDate.of(2027, 4, 12), CancelPolicy.REFUNDABLE);

        propertyService.updateReservationMode(property.getId(), owner.getEmail(), ReservationMode.OWNER_APPROVAL);
        entityManager.flush();
        entityManager.clear();

        Property changedProperty = propertyRepository.findById(property.getId()).orElseThrow();
        Booking unchangedBooking = bookingRepository.findById(existingDirectBooking.getId()).orElseThrow();
        assertEquals(ReservationMode.OWNER_APPROVAL, changedProperty.getReservationMode());
        assertEquals(BookingApprovalStatus.ACCEPTED, unchangedBooking.getApprovalStatus());
        assertTrue(unchangedBooking.isActive());
        assertTrue(unchangedBooking.isPaid());
        assertThrows(IllegalArgumentException.class, () -> bookingService.confirmPaidBooking(renter.getEmail(),
                changedProperty.getId(), LocalDate.of(2027, 5, 10), LocalDate.of(2027, 5, 12),
                CancelPolicy.REFUNDABLE));

        propertyService.updateReservationMode(changedProperty.getId(), owner.getEmail(), ReservationMode.DIRECT);
        assertEquals(ReservationMode.DIRECT,
                propertyRepository.findById(changedProperty.getId()).orElseThrow().getReservationMode());
        Booking laterDirectBooking = bookingService.confirmPaidBooking(renter.getEmail(), changedProperty.getId(),
                LocalDate.of(2027, 6, 10), LocalDate.of(2027, 6, 12), CancelPolicy.REFUNDABLE);
        assertEquals(BookingApprovalStatus.ACCEPTED, laterDirectBooking.getApprovalStatus());
        assertTrue(laterDirectBooking.isPaid());
    }

    @Test
    void shouldPreservePendingReservationWhenOwnerChangesModeToDirect() {
        propertyService.updateReservationMode(property.getId(), owner.getEmail(), ReservationMode.OWNER_APPROVAL);
        Booking pending = bookingService.requestBooking(renter.getEmail(), property.getId(),
                LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 12), CancelPolicy.REFUNDABLE);

        propertyService.updateReservationMode(property.getId(), owner.getEmail(), ReservationMode.DIRECT);
        entityManager.flush();
        entityManager.clear();

        Booking unchanged = bookingRepository.findById(pending.getId()).orElseThrow();
        assertEquals(ReservationMode.DIRECT,
                propertyRepository.findById(property.getId()).orElseThrow().getReservationMode());
        assertEquals(BookingApprovalStatus.PENDING, unchanged.getApprovalStatus());
        assertFalse(unchanged.isActive());
        assertFalse(unchanged.isPaid());
    }

    @Test
    void shouldTreatLegacyPropertyWithoutModeAsDirect() {
        entityManager.createNativeQuery("update property set reservation_mode = null where id = :id")
                .setParameter("id", property.getId())
                .executeUpdate();
        entityManager.clear();

        Property legacyProperty = propertyRepository.findById(property.getId()).orElseThrow();

        assertEquals(ReservationMode.DIRECT, legacyProperty.getReservationMode());
    }

    @Test
    void shouldNotAllowOwnerToChangeAnotherOwnersPropertyMode() {
        User otherOwner = new User("mode-owner@test.com", "hashed", "Otro propietario");
        otherOwner.becomeOwner();
        userRepository.save(otherOwner);

        assertThrows(IllegalArgumentException.class, () -> propertyService.updateReservationMode(
                property.getId(), otherOwner.getEmail(), ReservationMode.OWNER_APPROVAL));
    }

    @Test
    void shouldPersistSelectedModeWhenOwnerCreatesProperty() {
        Property directProperty = new Property(null, "Alta directa única", "piso", 70.0, 60);
        setRequiredAddress(directProperty);
        Property createdDirect = propertyService.crearParaPropietario(directProperty, null, owner.getEmail());

        Property approvalProperty = new Property(null, "Alta aprobación única", "piso", 90.0, 80);
        setRequiredAddress(approvalProperty);
        approvalProperty.setReservationMode(ReservationMode.OWNER_APPROVAL);
        Property createdApproval = propertyService.crearParaPropietario(approvalProperty, null, owner.getEmail());
        entityManager.flush();
        entityManager.clear();

        assertEquals(owner.getEmail(), propertyRepository.findById(createdDirect.getId()).orElseThrow()
                .getOwner().getUser().getEmail());
        assertEquals(ReservationMode.DIRECT,
                propertyRepository.findById(createdDirect.getId()).orElseThrow().getReservationMode());
        assertEquals(ReservationMode.OWNER_APPROVAL,
                propertyRepository.findById(createdApproval.getId()).orElseThrow().getReservationMode());
    }

    private void setRequiredAddress(Property property) {
        property.setCity("Toledo");
        property.setStreet(property.getAddress());
        property.setPortal("1");
        property.setFloor("1º");
    }

    @Test
    void shouldShowReservationModeSelectorsOnlyToOwners() throws Exception {
        mockMvc.perform(get("/publish").session(sessionWithRole(owner.getEmail(), "ROLE_OWNER")))
                .andExpect(status().isOk())
                .andExpect(view().name("Formulary"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"reservationMode\"")));

        mockMvc.perform(get("/properties/{id}/edit", property.getId())
                .session(sessionWithRole(owner.getEmail(), "ROLE_OWNER")))
                .andExpect(status().isOk())
                .andExpect(view().name("EditProperty"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"reservationMode\"")));

        mockMvc.perform(get("/properties/{id}/edit", property.getId())
                .session(sessionWithRole(renter.getEmail(), "ROLE_RENTER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldShowApplicableModeAndOnlyItsReservationAction() throws Exception {
        mockMvc.perform(get("/").session(sessionWithRole(owner.getEmail(), "ROLE_OWNER")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Reserva directa")));
        mockMvc.perform(get("/reservar/{id}", property.getId())
                .session(sessionWithRole(renter.getEmail(), "ROLE_RENTER")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Continuar al pago")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Solicitar confirmación al propietario"))));

        propertyService.updateReservationMode(property.getId(), owner.getEmail(), ReservationMode.OWNER_APPROVAL);
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/").session(sessionWithRole(owner.getEmail(), "ROLE_OWNER")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Bajo confirmación del propietario")));
        mockMvc.perform(get("/reservar/{id}", property.getId())
                .session(sessionWithRole(renter.getEmail(), "ROLE_RENTER")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Solicitar confirmación al propietario")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Continuar al pago"))));
    }

    private MockHttpSession sessionWithRole(String email, String role) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new TestingAuthenticationToken(email, "test", role));
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        return session;
    }
}
